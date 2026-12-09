package com.cg.bookstore_frontend.controller;

import com.cg.bookstore_frontend.dto.PublisherDto;
import com.cg.bookstore_frontend.service.PublisherService;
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

    // 1. Directory List with 10-per-page Pagination + Search
    @GetMapping
    public String listPublishers(
            @RequestParam(value = "keyword", required = false) String keyword,
            @RequestParam(value = "page", defaultValue = "0") int page,
            @RequestParam(value = "size", defaultValue = "10") int size,
            Model model) {

        if (size <= 0) size = 10;
        if (page < 0) page = 0;

        List<PublisherDto> allRecords = (keyword != null && !keyword.isBlank())
                ? publisherService.searchPublishers(keyword)
                : publisherService.getAllPublishers(0, 500);

        int totalElements = allRecords.size();
        int totalPages = Math.max(1, (int) Math.ceil((double) totalElements / size));

        if (page >= totalPages) {
            page = totalPages - 1;
        }

        int fromIndex = page * size;
        int toIndex = Math.min(fromIndex + size, totalElements);

        List<PublisherDto> publishers = (fromIndex < totalElements)
                ? allRecords.subList(fromIndex, toIndex)
                : List.of();

        int startRecord = (totalElements == 0) ? 0 : fromIndex + 1;
        int endRecord = toIndex;

        model.addAttribute("publishers", publishers);
        model.addAttribute("keyword", keyword);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("totalElements", totalElements);
        model.addAttribute("startRecord", startRecord);
        model.addAttribute("endRecord", endRecord);

        return "publishers/list";
    }

    // 2. View Publisher Details
    @GetMapping("/{id}")
    public String viewPublisherDetails(@PathVariable("id") String id,
                                       Model model,
                                       RedirectAttributes redirectAttributes) {
        PublisherDto publisher = publisherService.getPublisherById(id);
        if (publisher == null) {
            redirectAttributes.addFlashAttribute("error", "Publisher not found with ID: " + id);
            return "redirect:/publishers";
        }
        model.addAttribute("publisher", publisher);
        model.addAttribute("titles", publisherService.getTitlesByPublisher(id));
        return "publishers/detail";
    }

    // 3. Add Publisher Form
    @GetMapping("/add")
    public String showAddForm(Model model) {
        if (!model.containsAttribute("publisher")) {
            model.addAttribute("publisher", new PublisherDto());
        }
        listPublishers(null, 0, 10, model);
        return "publishers/add";
    }

    @PostMapping("/add")
    public String createPublisher(@ModelAttribute("publisher") PublisherDto publisher,
                                  Model model,
                                  RedirectAttributes redirectAttributes) {
        String error = publisherService.createPublisher(publisher);
        if (error != null) {
            model.addAttribute("error", error);
            listPublishers(null, 0, 10, model);
        return "publishers/add";
        }
        redirectAttributes.addFlashAttribute("success", "Publisher added successfully!");
        return "redirect:/publishers";
    }

    // 4. Edit Publisher Form
    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable("id") String id,
                               Model model,
                               RedirectAttributes redirectAttributes) {
        PublisherDto publisher = publisherService.getPublisherById(id);
        if (publisher == null) {
            redirectAttributes.addFlashAttribute("error", "Publisher not found with ID: " + id);
            return "redirect:/publishers";
        }
        model.addAttribute("publisher", publisher);
        listPublishers(null, 0, 10, model);
        return "publishers/edit";
    }

    @PostMapping("/{id}/edit")
    public String updatePublisher(@PathVariable("id") String id,
                                  @ModelAttribute("publisher") PublisherDto publisher,
                                  Model model,
                                  RedirectAttributes redirectAttributes) {
        publisher.setPubId(id);
        String error = publisherService.updatePublisher(id, publisher);
        if (error != null) {
            model.addAttribute("error", error);
            listPublishers(null, 0, 10, model);
        return "publishers/edit";
        }
        redirectAttributes.addFlashAttribute("success", "Publisher updated successfully!");
        return "redirect:/publishers";
    }
}