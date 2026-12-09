package com.cg.frontend.controller;

import com.cg.frontend.dto.PageMetaDto;
import com.cg.frontend.dto.PublisherDto;
import com.cg.frontend.dto.RoySchedDto;
import com.cg.frontend.dto.TitleAuthorDto;
import com.cg.frontend.dto.TitleDto;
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

    // ── List ──────────────────────────────────────────────────────────────────

    @GetMapping
    public String listTitles(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "8") int size,
            @RequestParam(required = false) String search,
            Model model) {

        List<TitleDto> titles;
        PageMetaDto pageMeta;

        try {
            if (search != null && !search.isBlank()) {
                titles = titleService.searchTitles(search.trim());
                pageMeta = new PageMetaDto();
                pageMeta.setTotalElements(titles.size());
                pageMeta.setTotalPages(1);
                pageMeta.setNumber(0);
                pageMeta.setSize(Math.max(titles.size(), size));
            } else {
                titles = titleService.getAllTitles(page, size);
                pageMeta = titleService.getPageMeta(page, size);
            }
        } catch (Exception ex) {
            titles = List.of();
            pageMeta = new PageMetaDto();
            model.addAttribute("errorMsg", "Unable to load titles from backend: " + ex.getMessage());
        }

        model.addAttribute("titles", titles);
        model.addAttribute("pageMeta", pageMeta);
        model.addAttribute("currentPage", page);
        model.addAttribute("pageSize", size);
        model.addAttribute("search", search);
        model.addAttribute("publishers", titleService.getAllPublishers());
        model.addAttribute("authors", titleService.getAllAuthors());
        model.addAttribute("pageTitle", "Titles & Royalty Schedules — Book Partner Portal");
        return "titles/list";
    }

    // ── Detail ────────────────────────────────────────────────────────────────

    @GetMapping("/{titleId}")
    public String viewTitle(@PathVariable String titleId, Model model, RedirectAttributes ra) {
        try {
            TitleDto title = titleService.getTitleById(titleId);
            if (title == null) {
                ra.addFlashAttribute("errorMsg", "Title '" + titleId + "' was not found.");
                return "redirect:/titles";
            }

            List<TitleAuthorDto> titleAuthors = titleService.getAuthorsByTitle(titleId);
            List<RoySchedDto> royScheds = titleService.getRoySchedByTitle(titleId);
            List<Map<String, String>> allAuthors = titleService.getAllAuthors();

            Map<String, String> authorNames = new LinkedHashMap<>();
            for (Map<String, String> a : allAuthors) {
                String auId = a.get("auId");
                if (auId != null && !auId.isBlank()) {
                    authorNames.put(auId, (a.getOrDefault("auFname", "") + " " + a.getOrDefault("auLname", "")).trim());
                }
            }

            Map<String, String> publisherNames = new LinkedHashMap<>();
            for (PublisherDto pub : titleService.getAllPublishers()) {
                if (pub.getPubId() != null) {
                    publisherNames.put(pub.getPubId(), pub.getPubName());
                }
            }

            model.addAttribute("title", title);
            model.addAttribute("titleAuthors", titleAuthors);
            model.addAttribute("royScheds", royScheds);
            model.addAttribute("authorNames", authorNames);
            model.addAttribute("publisherNames", publisherNames);
            model.addAttribute("publishers", titleService.getAllPublishers());
            model.addAttribute("pageTitle", "Title Detail — " + (title.getTitle() != null ? title.getTitle() : titleId));
            return "titles/detail";
        } catch (Exception ex) {
            ra.addFlashAttribute("errorMsg", "Unable to load title details: " + ex.getMessage());
            return "redirect:/titles";
        }
    }

    // ── Create (Titles only; roysched and titleauthor are read-only) ─────────

    @PostMapping("/create")
    public String createTitle(
            @ModelAttribute TitleDto titleDto,
            RedirectAttributes ra) {

        if (titleDto.getTitleId() == null || titleDto.getTitleId().isBlank()) {
            ra.addFlashAttribute("errorMsg", "Title ID is required.");
            return "redirect:/titles?error=create";
        }
        if (titleDto.getTitle() == null || titleDto.getTitle().isBlank()) {
            ra.addFlashAttribute("errorMsg", "Title name is required.");
            return "redirect:/titles?error=create";
        }

        String error = titleService.createTitle(titleDto);
        if (error != null) {
            ra.addFlashAttribute("errorMsg", error);
            return "redirect:/titles?error=create";
        }

        return "redirect:/titles?success=create";
    }

    // ── Update (Titles only; preserves existing pubId if omitted) ────────────

    @PostMapping("/update/{titleId}")
    public String updateTitle(
            @PathVariable String titleId,
            @ModelAttribute TitleDto titleDto,
            RedirectAttributes ra) {

        titleDto.setTitleId(titleId);
        if (titleDto.getPubId() == null || titleDto.getPubId().isBlank()) {
            TitleDto existing = titleService.getTitleById(titleId);
            if (existing != null && existing.getResolvedPubId() != null) {
                titleDto.setPubId(existing.getResolvedPubId());
            }
        }

        String error = titleService.updateTitle(titleId, titleDto);
        if (error != null) {
            ra.addFlashAttribute("errorMsg", error);
            return "redirect:/titles/" + titleId + "?error=update";
        }

        return "redirect:/titles/" + titleId + "?success=update";
    }

    // ── Read-Only Royalty Schedule Lookup ────────────────────────────────────

    @GetMapping("/{titleId}/royscheds")
    @ResponseBody
    public List<RoySchedDto> getRoyScheds(@PathVariable String titleId) {
        return titleService.getRoySchedByTitle(titleId);
    }
}