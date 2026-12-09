package com.cg.frontend.controller;

import com.cg.frontend.dto.JobDto;
import com.cg.frontend.dto.EmployeeDto;
import com.cg.frontend.service.JobService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/jobs")
public class JobController {

    private final JobService jobService;

    public JobController(JobService jobService) {
        this.jobService = jobService;
    }

    // All Jobs with pagination
    @GetMapping
    public String listJobs(
            @RequestParam(defaultValue = "") String keyword,
            @RequestParam(defaultValue = "1") int page,
            Model model) {

        loadJobs(keyword, page, model);

        return "jobs/list";
    }

    // Load maximum 10 jobs per page
    private void loadJobs(
            String keyword,
            int page,
            Model model) {

        int pageSize = 10;

        List<JobDto> jobs = List.of();

        try {

            if (keyword.isBlank()) {
                jobs = jobService.getAllJobs();
            } else {
                jobs = jobService.searchJobs(keyword.trim());
            }

        } catch (RestClientException ex) {
            model.addAttribute("error", getErrorMessage(ex));
        }

        int totalJobs = jobs.size();

        int totalPages = Math.max(
                1,
                (int) Math.ceil((double) totalJobs / pageSize)
        );

        page = Math.max(1, Math.min(page, totalPages));

        int start = (page - 1) * pageSize;

        int end = Math.min(start + pageSize, totalJobs);

        model.addAttribute("jobs", jobs.subList(start, end));
        model.addAttribute("keyword", keyword);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("totalJobs", totalJobs);
        model.addAttribute("startJob",
                totalJobs == 0 ? 0 : start + 1);
        model.addAttribute("endJob", end);
    }

    // Open Add Job popup
    @GetMapping("/add")
    public String showAddForm(
            @RequestParam(defaultValue = "") String keyword,
            @RequestParam(defaultValue = "1") int page,
            Model model) {

        loadJobs(keyword, page, model);

        model.addAttribute("popup", "add");
        model.addAttribute("formJob", new JobDto());
        model.addAttribute("fromDetail", false);

        return "jobs/list";
    }

    // Save new job
    @PostMapping("/add")
    public String addJob(
            @ModelAttribute("formJob") JobDto job,
            @RequestParam(defaultValue = "") String keyword,
            @RequestParam(defaultValue = "1") int page,
            Model model,
            RedirectAttributes redirectAttributes) {

        String error = validateJob(job);

        if (error == null) {

            try {

                jobService.addJob(job);

                redirectAttributes.addFlashAttribute(
                        "success",
                        "Job added successfully."
                );

                redirectAttributes.addAttribute("page", page);
                redirectAttributes.addAttribute("keyword", keyword);

                return "redirect:/jobs";

            } catch (RestClientException ex) {

                error = getErrorMessage(ex);
            }
        }

        loadJobs(keyword, page, model);

        model.addAttribute("popup", "add");
        model.addAttribute("formJob", job);
        model.addAttribute("popupError", error);
        model.addAttribute("fromDetail", false);

        return "jobs/list";
    }

    // Open Edit Job popup
    @GetMapping("/{jobId}/edit")
    public String showEditForm(
            @PathVariable Short jobId,
            @RequestParam(defaultValue = "") String keyword,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "false") boolean fromDetail,
            Model model,
            RedirectAttributes redirectAttributes) {

        try {

            JobDto job = jobService.getJobById(jobId);

            model.addAttribute("popup", "edit");
            model.addAttribute("formJob", job);
            model.addAttribute("fromDetail", fromDetail);

            if (fromDetail) {

                loadJobDetails(jobId, model);

                return "jobs/detail";
            }

            loadJobs(keyword, page, model);

            return "jobs/list";

        } catch (RestClientException ex) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    getErrorMessage(ex)
            );

            return "redirect:/jobs";
        }
    }

    // Update existing job
    @PostMapping("/{jobId}/edit")
    public String updateJob(
            @PathVariable Short jobId,
            @ModelAttribute("formJob") JobDto job,
            @RequestParam(defaultValue = "") String keyword,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "false") boolean fromDetail,
            Model model,
            RedirectAttributes redirectAttributes) {

        job.setJobId(jobId);

        String error = validateJob(job);

        if (error == null) {

            try {

                jobService.updateJob(jobId, job);

                redirectAttributes.addFlashAttribute(
                        "success",
                        "Job updated successfully."
                );

                if (fromDetail) {
                    return "redirect:/jobs/" + jobId;
                }

                redirectAttributes.addAttribute("page", page);
                redirectAttributes.addAttribute("keyword", keyword);

                return "redirect:/jobs";

            } catch (RestClientException ex) {

                error = getErrorMessage(ex);
            }
        }

        model.addAttribute("popup", "edit");
        model.addAttribute("formJob", job);
        model.addAttribute("popupError", error);
        model.addAttribute("fromDetail", fromDetail);

        if (fromDetail) {

            try {

                loadJobDetails(jobId, model);

                return "jobs/detail";

            } catch (RestClientException ex) {

                redirectAttributes.addFlashAttribute(
                        "error",
                        getErrorMessage(ex)
                );

                return "redirect:/jobs";
            }
        }

        loadJobs(keyword, page, model);

        return "jobs/list";
    }

    // Load job and associated employees
    private void loadJobDetails(
            Short jobId,
            Model model) {

        JobDto job = jobService.getJobById(jobId);

        List<EmployeeDto> employees =
                jobService.getEmployeesByJobId(jobId);

        job.setEmployeeCount(employees.size());

        model.addAttribute("job", job);
        model.addAttribute("employees", employees);
        model.addAttribute("keyword", "");
        model.addAttribute("currentPage", 1);
    }

    // Job Details
    @GetMapping("/{jobId}")
    public String jobDetails(
            @PathVariable Short jobId,
            Model model,
            RedirectAttributes redirectAttributes) {

        try {

            loadJobDetails(jobId, model);

            return "jobs/detail";

        } catch (RestClientException ex) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    getErrorMessage(ex)
            );

            return "redirect:/jobs";
        }
    }

    // Employee Details - Read Only
    @GetMapping("/employee/{empId}")
    public String employeeDetails(
            @PathVariable String empId,
            Model model,
            RedirectAttributes redirectAttributes) {

        try {

            EmployeeDto employee =
                    jobService.getEmployeeById(empId);

            JobDto job =
                    jobService.getJobById(employee.getJobId());

            model.addAttribute("employee", employee);
            model.addAttribute("job", job);

            return "jobs/employee-detail";

        } catch (RestClientException ex) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    getErrorMessage(ex)
            );

            return "redirect:/jobs";
        }
    }

    // Job validation
    private String validateJob(JobDto job) {

        if (job.getJobDesc() == null ||
                job.getJobDesc().isBlank()) {

            return "Job designation is required.";
        }

        job.setJobDesc(job.getJobDesc().trim());

        if (job.getJobDesc().length() > 50) {

            return "Job designation cannot exceed 50 characters.";
        }

        if (job.getMinLvl() == null ||
                job.getMaxLvl() == null) {

            return "Minimum and maximum levels are required.";
        }

        if (job.getMinLvl() < 10 ||
                job.getMinLvl() > 250 ||
                job.getMaxLvl() < 10 ||
                job.getMaxLvl() > 250) {

            return "Job levels must be between 10 and 250.";
        }

        if (job.getMinLvl() > job.getMaxLvl()) {

            return "Minimum level cannot exceed maximum level.";
        }

        return null;
    }

    // Backend error handling
    private String getErrorMessage(RestClientException ex) {

        if (ex instanceof RestClientResponseException response) {

            return "Backend rejected the request. HTTP "
                    + response.getStatusCode()
                    + ": "
                    + response.getResponseBodyAsString();
        }

        return "Unable to connect to backend server.";
    }
}