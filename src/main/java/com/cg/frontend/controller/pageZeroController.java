package com.cg.frontend.controller;

import com.cg.frontend.dto.JobDto;
import com.cg.frontend.service.JobService;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.client.RestClient;

import java.util.List;

@Controller
public class pageZeroController {

    private final JobService jobService;
    private final RestClient restClient;

    public pageZeroController(
            JobService jobService,
            RestClient restClient) {
        this.jobService = jobService;
        this.restClient = restClient;
    }

    // Displays the common homepage
    @GetMapping("/")
    public String showLandingPage(Model model) {
        model.addAttribute("pageTitle", "Book Partner Portal");
        return "page0";
    }

    // Afzal - Publishers (JSON)
    @GetMapping("/api/publishers")
    @ResponseBody
    public ResponseEntity<String> openPublishers() {
        return restClient.get()
                .uri("/publishers")
                .retrieve()
                .toEntity(String.class);
    }

    // Aniket - Stores (JSON)
    @GetMapping("/api/stores")
    @ResponseBody
    public ResponseEntity<String> openStores() {
        return restClient.get()
                .uri("/stores")
                .retrieve()
                .toEntity(String.class);
    }

    // Pooja - Jobs (JSON)
    @GetMapping("/api/jobs")
    @ResponseBody
    public ResponseEntity<List<JobDto>> openJobs() {
        return ResponseEntity.ok(jobService.getAllJobs());
    }

    // Pranali - Titles (JSON)
    @GetMapping("/api/titles")
    @ResponseBody
    public ResponseEntity<String> openTitles() {
        return restClient.get()
                .uri("/titles")
                .retrieve()
                .toEntity(String.class);
    }
}