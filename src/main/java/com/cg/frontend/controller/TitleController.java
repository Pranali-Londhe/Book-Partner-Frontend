package com.cg.frontend.controller;

import com.cg.frontend.dto.*;
import com.cg.frontend.service.TitleService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/titles")
public class TitleController {

    private final TitleService titleService;

    public TitleController(TitleService titleService) {
        this.titleService = titleService;
    }

        @GetMapping
    public String listTitles(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "") String search,
            @RequestParam(defaultValue = "") String type,
            @RequestParam(defaultValue = "") String publisher,
            Model model) {

        List<TitleDto> allTitles = new java.util.ArrayList<>();

        PageMetaDto backendMeta = titleService.getPageMeta(0, 100);

        for (int i = 0; i < backendMeta.getTotalPages(); i++) {
            allTitles.addAll(titleService.getAllTitles(i, 100));
        }

        List<PublisherDto> publishers =
                titleService.getAllPublishers();

        model.addAttribute("types", allTitles.stream()
                .map(TitleDto::getType)
                .filter(java.util.Objects::nonNull)
                .distinct()
                .sorted()
                .toList());

        String term = search.trim()
                .toLowerCase(java.util.Locale.ROOT);

        List<TitleDto> filtered = allTitles.stream()
                .filter(t -> term.isEmpty()
                        || String.valueOf(t.getTitleId())
                        .toLowerCase(java.util.Locale.ROOT).contains(term)
                        || String.valueOf(t.getTitle())
                        .toLowerCase(java.util.Locale.ROOT).contains(term))
                .filter(t -> type.isBlank()
                        || type.equalsIgnoreCase(t.getType()))
                .filter(t -> publisher.isBlank()
                        || publisher.equals(t.getResolvedPubId()))
                .toList();

        size = Math.max(1, Math.min(size, 100));

        int total = filtered.size();
        int totalPages = Math.max(1,
                (int) Math.ceil((double) total / size));

        page = Math.max(0, Math.min(page, totalPages - 1));

        int start = page * size;
        int end = Math.min(start + size, total);

        PageMetaDto pageMeta = new PageMetaDto();
        pageMeta.setTotalElements(total);
        pageMeta.setTotalPages(totalPages);
        pageMeta.setNumber(page);
        pageMeta.setSize(size);

        model.addAttribute("titles", filtered.subList(start, end));
        model.addAttribute("pageMeta", pageMeta);
        model.addAttribute("currentPage", page);
        model.addAttribute("pageSize", size);
        model.addAttribute("search", search);
        model.addAttribute("type", type);
        model.addAttribute("publisher", publisher);
        model.addAttribute("publishers", publishers);
        model.addAttribute("pageTitle", "Titles - Pranali's Module");

        return "titles/list";
    }
@GetMapping("/{titleId}")
    public String viewTitle(@PathVariable String titleId, Model model) {

        TitleDto title = titleService.getTitleById(titleId);

        if (title == null) {
            return "redirect:/titles";
        }

        List<RoySchedDto> royScheds =
                titleService.getRoySchedByTitle(titleId);

        List<PublisherDto> publishers =
                titleService.getAllPublishers();

        Map<String, String> publisherNames = new LinkedHashMap<>();

        for (PublisherDto pub : publishers) {
            publisherNames.put(pub.getPubId(), pub.getPubName());
        }

        model.addAttribute("title", title);
        model.addAttribute("royScheds", royScheds);
        model.addAttribute("publisherNames", publisherNames);
        model.addAttribute("publishers", publishers);
        model.addAttribute("pageTitle", "Title Detail - " + title.getTitle());

        return "titles/detail";
    }

    @PostMapping("/create")
    public String createTitle(
            @ModelAttribute TitleDto titleDto,
            RedirectAttributes ra) {

        String error = titleService.createTitle(titleDto);

        if (error != null) {
            ra.addFlashAttribute("errorMsg", error);
            return "redirect:/titles?error=create";
        }

        return "redirect:/titles?success=create";
    }

    @PostMapping("/update/{titleId}")
    public String updateTitle(
            @PathVariable String titleId,
            @ModelAttribute TitleDto titleDto,
            RedirectAttributes ra) {

        titleDto.setTitleId(titleId);

        String error = titleService.updateTitle(titleId, titleDto);

        if (error != null) {
            ra.addFlashAttribute("errorMsg", error);
            return "redirect:/titles/" + titleId + "?error=update";
        }

        return "redirect:/titles/" + titleId + "?success=update";
    }

    @GetMapping("/{titleId}/royscheds")
    @ResponseBody
    public List<RoySchedDto> getRoyScheds(
            @PathVariable String titleId) {

        return titleService.getRoySchedByTitle(titleId);
    }
}