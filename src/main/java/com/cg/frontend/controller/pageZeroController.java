// Defines the frontend controller package
package com.cg.frontend.controller;

// Imports the MVC controller annotation
import org.springframework.stereotype.Controller;

// Imports Model for Thymeleaf
import org.springframework.ui.Model;

// Imports GET mapping
import org.springframework.web.bind.annotation.GetMapping;

// Registers the homepage controller
@Controller
public class pageZeroController {

    // Displays the common homepage
    @GetMapping("/")
    public String showLandingPage(Model model) {

        // Sets the page title
        model.addAttribute("pageTitle", "Book Partner Portal");

        // Returns the Thymeleaf template
        return "page0";
    }
}