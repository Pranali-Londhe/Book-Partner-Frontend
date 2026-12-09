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

    // All jobs and search jobs
    @GetMapping
    public String listJobs(
            @RequestParam(defaultValue = "")
            String keyword,
            Model model) {

        model.addAttribute("keyword", keyword);

        try {

            List<JobDto> jobs = keyword.isBlank()
                    ? jobService.getAllJobs()
                    : jobService.searchJobs(keyword);

            model.addAttribute("jobs", jobs);

        } catch (RestClientException ex) {

            model.addAttribute("jobs", List.of());
            model.addAttribute(
                    "error",
                    "Unable to load jobs. Check backend server."
            );
        }

        return "jobs/list";
    }

    // Job details and job-wise employees
    @GetMapping("/{jobId}")
    public String jobDetails(
            @PathVariable Short jobId,
            Model model,
            RedirectAttributes redirectAttributes) {

        try {

            JobDto job = jobService.getJobById(jobId);

            List<EmployeeDto> employees =
                    jobService.getEmployeesByJobId(jobId);

            job.setEmployeeCount(employees.size());

            model.addAttribute("job", job);
            model.addAttribute("employees", employees);

            return "jobs/detail";

        } catch (RestClientException ex) {

            redirectAttributes.addFlashAttribute(
                    "error", "Unable to load job details."
            );

            return "redirect:/jobs";
        }
    }

    // Employee details - read only
    @GetMapping("/employee/{empId}")
    public String employeeDetails(
            @PathVariable String empId,
            Model model,
            RedirectAttributes redirectAttributes) {

        try {

            EmployeeDto employee =
                    jobService.getEmployeeById(empId);

            JobDto job = jobService.getJobById(
                    employee.getJobId()
            );

            model.addAttribute("employee", employee);
            model.addAttribute("job", job);

            return "jobs/employee-detail";

        } catch (RestClientException ex) {

            redirectAttributes.addFlashAttribute(
                    "error", "Unable to load employee details."
            );

            return "redirect:/jobs";
        }
    }

    // Open add job form
    @GetMapping("/add")
    public String showAddForm(Model model) {

        model.addAttribute("job", new JobDto());

        return "jobs/add";
    }

    // Create job
    @PostMapping("/add")
    public String addJob(
            @ModelAttribute("job") JobDto job,
            Model model,
            RedirectAttributes redirectAttributes) {

        String error = validateJob(job);

        if (error != null) {

            model.addAttribute("error", error);

            return "jobs/add";
        }

        try {

            jobService.addJob(job);

            redirectAttributes.addFlashAttribute(
                    "success",
                    "Job added successfully."
            );

            return "redirect:/jobs";

        } catch (RestClientException ex) {

            model.addAttribute(
                    "error", getErrorMessage(ex)
            );

            return "jobs/add";
        }
    }

    // Open edit job form
    @GetMapping("/{jobId}/edit")
    public String showEditForm(
            @PathVariable Short jobId,
            Model model,
            RedirectAttributes redirectAttributes) {

        try {

            model.addAttribute(
                    "job",
                    jobService.getJobById(jobId)
            );

            return "jobs/edit";

        } catch (RestClientException ex) {

            redirectAttributes.addFlashAttribute(
                    "error", "Unable to load job."
            );

            return "redirect:/jobs";
        }
    }

    // Update job
    @PostMapping("/{jobId}/edit")
    public String updateJob(
            @PathVariable Short jobId,
            @ModelAttribute("job") JobDto job,
            Model model,
            RedirectAttributes redirectAttributes) {

        job.setJobId(jobId);

        String error = validateJob(job);

        if (error != null) {

            model.addAttribute("error", error);

            return "jobs/edit";
        }

        try {

            jobService.updateJob(jobId, job);

            redirectAttributes.addFlashAttribute(
                    "success",
                    "Job updated successfully."
            );

            return "redirect:/jobs/" + jobId;

        } catch (RestClientException ex) {

            model.addAttribute(
                    "error", getErrorMessage(ex)
            );

            return "jobs/edit";
        }
    }

    // Frontend validation
    private String validateJob(JobDto job) {

        if (job.getJobDesc() == null
                || job.getJobDesc().isBlank()) {

            return "Job description is required.";
        }

        if (job.getJobDesc().length() > 50) {

            return "Job description cannot exceed 50 characters.";
        }

        if (job.getMinLvl() == null
                || job.getMaxLvl() == null) {

            return "Both levels are required.";
        }

        if (job.getMinLvl() < 10
                || job.getMinLvl() > 250
                || job.getMaxLvl() < 10
                || job.getMaxLvl() > 250) {

            return "Job levels must be between 10 and 250.";
        }

        if (job.getMinLvl() > job.getMaxLvl()) {

            return "Minimum level cannot exceed maximum level.";
        }

        return null;
    }

    private String getErrorMessage(
            RestClientException ex) {

        if (ex instanceof RestClientResponseException response) {

            return "Backend rejected the request. HTTP "
                    + response.getStatusCode().value()
                    + ": "
                    + response.getResponseBodyAsString();
        }

        return "Unable to connect to backend server.";
    }
}