package com.cg.frontend.controller;

import com.cg.frontend.dto.StoreDTO;
import com.cg.frontend.dto.StoreDiscountDTO;
import com.cg.frontend.service.StoreService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/stores")
public class StoreController {

    private final StoreService storeService;

    public StoreController(StoreService storeService) {
        this.storeService = storeService;
    }

    // Main Stores table page
    @GetMapping
    public String listStores(Model model) {
        model.addAttribute("stores", storeService.getAllStores());
        return "stores/list";
    }

    // Create Store (called from popup modal -> sends POST to backend)
    @PostMapping("/create")
    public String createStore(@ModelAttribute StoreDTO storeDTO, RedirectAttributes redirectAttributes) {
        try {
            storeService.createStore(storeDTO);
            redirectAttributes.addFlashAttribute("successMessage", "Store created successfully.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Create failed: " + e.getMessage());
        }
        return "redirect:/stores";
    }

    // Update Store (called from popup modal -> sends PUT to backend)
    @PostMapping("/update")
    public String updateStore(@ModelAttribute StoreDTO storeDTO, RedirectAttributes redirectAttributes) {
        try {
            storeService.updateStore(storeDTO.getStorId(), storeDTO);
            redirectAttributes.addFlashAttribute("successMessage", "Store updated successfully.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Update failed: " + e.getMessage());
        }
        return "redirect:/stores";
    }

    // New Page: Joined Store + Discounts details when clicking a store row
    @GetMapping("/{storId}")
    public String viewStoreDetails(@PathVariable String storId, Model model) {
        StoreDTO store = storeService.getStoreById(storId);
        List<StoreDiscountDTO> discounts = storeService.getJoinedDiscountsForStore(storId);

        model.addAttribute("store", store);
        model.addAttribute("discounts", discounts);
        return "stores/detail";
    }
}