package com.cg.frontend.controller;

import com.cg.frontend.service.PublisherService;

import com.cg.frontend.dto.AssociatedBooksDto;
import com.cg.frontend.dto.AuthorDto;
import com.cg.frontend.dto.EmployeeDto;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/publishers")
public class PublisherController {

    private final PublisherService publisherService;

    public PublisherController(PublisherService publisherService) {
        this.publisherService = publisherService;
    }

    // Publisher List
    @GetMapping
    public String listPublishers(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "8") int size,
            @RequestParam(required = false) String search,
            Model model) {

        // Validate pagination values
        page = Math.max(page, 0);
        size = Math.max(size, 1);

        List<AssociatedBooksDto.PublisherDto> publishers;
        AuthorDto.PageMetaDto pageMeta;

        if (search != null && !search.isBlank()) {

            publishers = publisherService.searchPublishers(search);

            pageMeta = new AuthorDto.PageMetaDto();
            pageMeta.setTotalElements(publishers.size());
            pageMeta.setTotalPages(publishers.isEmpty() ? 0 : 1);
            pageMeta.setNumber(0);
            pageMeta.setSize(publishers.size());

        } else {

            publishers = publisherService.getAllPublishers(page, size);
            pageMeta = publisherService.getPageMeta(page, size);
        }

        model.addAttribute("publishers", publishers);
        model.addAttribute("pageMeta", pageMeta);
        model.addAttribute("currentPage", page);
        model.addAttribute("pageSize", size);
        model.addAttribute("search", search);
        model.addAttribute("newPublisher", new AssociatedBooksDto.PublisherDto());
        model.addAttribute("pageTitle", "Publishers — Kartik's Module");

        return "publishers/list";
    }

    // Publisher Details
    @GetMapping("/{pubId}")
    public String viewPublisher(
            @PathVariable String pubId,
            Model model) {

        AssociatedBooksDto.PublisherDto publisher =
                publisherService.getPublisherById(pubId);

        if (publisher == null) {
            return "redirect:/publishers";
        }

        List<EmployeeDto.PublisherTitleDto> titles =
                publisherService.getTitlesByPublisher(pubId);

        model.addAttribute("publisher", publisher);
        model.addAttribute("titles", titles);

        model.addAttribute(
                "pageTitle",
                "Publisher Detail — " + publisher.getDisplayName()
        );

        return "publishers/detail";
    }

    // Create Publisher
    @PostMapping("/create")
    public String createPublisher(
            @ModelAttribute AssociatedBooksDto.PublisherDto publisher,
            RedirectAttributes ra) {

        String error = publisherService.createPublisher(publisher);

        if (error != null) {
            ra.addFlashAttribute("errorMsg", error);
            return "redirect:/publishers?error=create";
        }

        return "redirect:/publishers?success=create";
    }

    // Update Publisher
    @PostMapping("/update/{pubId}")
    public String updatePublisher(
            @PathVariable String pubId,
            @ModelAttribute AssociatedBooksDto.PublisherDto publisher,
            RedirectAttributes ra) {

        publisher.setPubId(pubId);

        String error =
                publisherService.updatePublisher(pubId, publisher);

        if (error != null) {
            ra.addFlashAttribute("errorMsg", error);
            return "redirect:/publishers?error=update";
        }

        return "redirect:/publishers?success=update";
    }
}
