package com.cg.frontend.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class JobService {

    private final RestTemplate restTemplate;

    @Value("${jobs.backend.base-url:http://localhost:8085/api}")
    private String backendUrl;

    public JobService() {
        this.restTemplate = new RestTemplate();
    }

    // Fetch all jobs
    public String getAllJobs() {
        return restTemplate.getForObject(
                backendUrl + "/jobs",
                String.class
        );
    }

    // Fetch particular job by ID
    public String getJobById(Short jobId) {
        return restTemplate.getForObject(
                backendUrl + "/jobs/" + jobId,
                String.class
        );
    }
}