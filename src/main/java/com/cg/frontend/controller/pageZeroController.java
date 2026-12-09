//// Defines the frontend controller package
//package com.cg.frontend.controller;
//
//// Imports Pooja's JobService
//import com.cg.frontend.service.JobService;
//
//// Imports HTTP response handling
//import org.springframework.http.ResponseEntity;
//
//// Imports the MVC controller annotation
//import org.springframework.stereotype.Controller;
//
//// Imports Model for Thymeleaf
//import org.springframework.ui.Model;
//
//// Imports GET mapping
//import org.springframework.web.bind.annotation.GetMapping;
//
//// Imports response body annotation
//import org.springframework.web.bind.annotation.ResponseBody;
//
//// Imports RestClient for backend communication
//import org.springframework.web.client.RestClient;
//
//// Registers the homepage controller
//@Controller
//public class pageZeroController {
//
//    // Stores the JobService dependency
//    private final JobService jobService;
//
//    // Stores the REST client dependency
//    private final RestClient restClient;
//
//    // Injects the required dependencies
//    public pageZeroController(
//            JobService jobService,
//            RestClient restClient) {
//
//        // Initializes JobService
//        this.jobService = jobService;
//
//        // Initializes RestClient
//        this.restClient = restClient;
//    }
//
//    // Displays the common homepage
//    @GetMapping("/")
//    public String showLandingPage(Model model) {
//
//        // Sets the page title
//        model.addAttribute("pageTitle", "Book Partner Portal");
//
//        // Returns the Thymeleaf template
//        return "page0";
//    }
//
//    // Afzal - Publishers
//    @GetMapping("/publishers")
//    @ResponseBody
//    public ResponseEntity<String> openPublishers() {
//
//        // Retrieves publisher records
//        return restClient.get()
//                .uri("/publishers")
//                .retrieve()
//                .toEntity(String.class);
//    }
//
//    // Aniket - Stores
//    @GetMapping("/stores")
//    @ResponseBody
//    public ResponseEntity<String> openStores() {
//
//        // Retrieves store records
//        return restClient.get()
//                .uri("/stores")
//                .retrieve()
//                .toEntity(String.class);
//    }
//
//    // Pooja - Jobs
//    @GetMapping("/jobs")
//    @ResponseBody
//    public ResponseEntity<String> openJobs() {
//
//        // Retrieves job records
//        return ResponseEntity.ok()
//                .header("Content-Type", "application/json")
//                .body(jobService.getAllJobs());
//    }
//
//    // Pranali - Titles
//    @GetMapping("/titles")
//    @ResponseBody
//    public ResponseEntity<String> openTitles() {
//
//        // Retrieves title records
//        return restClient.get()
//                .uri("/titles")
//                .retrieve()
//                .toEntity(String.class);
//    }
//
//} // End of pageZeroController
package com.cg.frontend.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.client.RestClient;

@Controller
public class pageZeroController {

    private final RestClient restClient;

    public pageZeroController(RestClient restClient) {
        this.restClient = restClient;
    }

    // Displays the common homepage
    @GetMapping("/")
    public String showLandingPage(Model model) {
        model.addAttribute("pageTitle", "Book Partner Portal");
        return "page0";
    }

    // Aniket - Stores (keep until StoreController is added)
    @GetMapping("/stores")
    @ResponseBody
    public ResponseEntity<String> openStores() {
        return restClient.get()
                .uri("/stores")
                .retrieve()
                .toEntity(String.class);
    }
}