package com.cg.frontend.service;

import com.cg.frontend.dto.JobDto;
import com.cg.frontend.dto.EmployeeDto;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class JobService {

    private final RestTemplate restTemplate;
    private final String backendUrl;

    public JobService(
            @Qualifier("jobsRestTemplate")
            RestTemplate restTemplate,

            @Value("${jobs.backend.base-url}")
            String backendUrl) {

        this.restTemplate = restTemplate;
        this.backendUrl =
                backendUrl.replaceAll("/+$", "");
    }

    // Get all jobs
    public List<JobDto> getAllJobs() {

        List<Map<String, Object>> records =
                getRecords(
                        backendUrl + "/jobs",
                        "jobs"
                );

        return convertJobs(records);
    }

    // Search jobs
    public List<JobDto> searchJobs(String keyword) {

        if (keyword == null || keyword.isBlank()) {
            return getAllJobs();
        }

        List<Map<String, Object>> records =
                getRecords(
                        backendUrl
                                + "/jobs/search/"
                                + "findByJobDescContainingIgnoreCase"
                                + "?jobDesc={keyword}",
                        "jobs",
                        keyword
                );

        return convertJobs(records);
    }

    // Get particular job
    public JobDto getJobById(Short jobId) {

        Map<String, Object> response =
                getResponse(
                        backendUrl + "/jobs/{jobId}",
                        jobId
                );

        return toJobDto(response);
    }

    // Get employees belonging to particular job
    public List<EmployeeDto> getEmployeesByJobId(
            Short jobId) {

        List<Map<String, Object>> records =
                getRecords(
                        backendUrl
                                + "/employees/search/findByJobId"
                                + "?jobId={jobId}"
                                + "&projection=employeeDetails",
                        "employees",
                        jobId
                );

        List<EmployeeDto> employees =
                new ArrayList<>();

        for (Map<String, Object> record : records) {
            employees.add(toEmployeeDto(record));
        }

        return employees;
    }

    // Employee details - read only
    public EmployeeDto getEmployeeById(String empId) {

        Map<String, Object> response =
                getResponse(
                        backendUrl
                                + "/employees/{empId}"
                                + "?projection=employeeDetails",
                        empId
                );

        return toEmployeeDto(response);
    }

    // Dynamic employee count
    public long getEmployeeCount(Short jobId) {

        return getEmployeesByJobId(jobId).size();
    }

    // Add new job using POST
    public void addJob(JobDto job) {

        restTemplate.postForEntity(
                backendUrl + "/jobs",
                createJobRequest(job),
                String.class
        );
    }

    // Update existing job using PUT
    public void updateJob(Short jobId, JobDto job) {

        restTemplate.put(
                backendUrl + "/jobs/{jobId}",
                createJobRequest(job),
                jobId
        );
    }

    // Create request body for POST and PUT
    private Map<String, Object> createJobRequest(
            JobDto job) {

        Map<String, Object> body =
                new LinkedHashMap<>();

        body.put("jobDesc", job.getJobDesc());
        body.put("minLvl", job.getMinLvl());
        body.put("maxLvl", job.getMaxLvl());

        return body;
    }

    // Convert jobs and calculate employee count
    private List<JobDto> convertJobs(
            List<Map<String, Object>> records) {

        List<JobDto> jobs = new ArrayList<>();

        for (Map<String, Object> record : records) {

            JobDto job = toJobDto(record);

            job.setEmployeeCount(
                    getEmployeeCount(job.getJobId())
            );

            jobs.add(job);
        }

        return jobs;
    }

    // Convert backend JSON to JobDto
    private JobDto toJobDto(
            Map<String, Object> data) {

        JobDto job = new JobDto();

        job.setJobId(shortValue(data.get("jobId")));
        job.setJobDesc(stringValue(data.get("jobDesc")));
        job.setMinLvl(intValue(data.get("minLvl")));
        job.setMaxLvl(intValue(data.get("maxLvl")));

        return job;
    }

    // Convert backend JSON to EmployeeDto
    private EmployeeDto toEmployeeDto(
            Map<String, Object> data) {

        EmployeeDto employee = new EmployeeDto();

        employee.setEmpId(
                stringValue(data.get("empId"))
        );

        employee.setFname(
                stringValue(data.get("fname"))
        );

        employee.setMinit(
                stringValue(data.get("minit"))
        );

        employee.setLname(
                stringValue(data.get("lname"))
        );

        employee.setJobId(
                shortValue(data.get("jobId"))
        );

        employee.setJobLvl(
                intValue(data.get("jobLvl"))
        );

        employee.setPubId(
                stringValue(data.get("pubId"))
        );

        employee.setHireDate(
                stringValue(data.get("hireDate"))
        );

        return employee;
    }

    // Read JSON response
    @SuppressWarnings("unchecked")
    private Map<String, Object> getResponse(
            String url, Object... variables) {

        Map<String, Object> response =
                restTemplate.getForObject(
                        url,
                        Map.class,
                        variables
                );

        if (response == null) {
            throw new IllegalStateException(
                    "Empty response from backend"
            );
        }

        return response;
    }

    // Extract records from Spring Data REST HAL response
    @SuppressWarnings("unchecked")
    private List<Map<String, Object>> getRecords(
            String url,
            String collection,
            Object... variables) {

        List<Map<String, Object>> records =
                new ArrayList<>();

        Map<String, Object> response =
                getResponse(url, variables);

        while (true) {

            Object embedded = response.get("_embedded");

            if (embedded instanceof Map<?, ?> map) {

                Object items = map.get(collection);

                if (items instanceof List<?> list) {

                    for (Object item : list) {

                        if (item instanceof Map<?, ?>) {
                            records.add(
                                    (Map<String, Object>) item
                            );
                        }
                    }
                }
            }

            Object links = response.get("_links");

            if (links instanceof Map<?, ?> linkMap
                    && linkMap.get("next")
                    instanceof Map<?, ?> next
                    && next.get("href") instanceof String href) {

                response = restTemplate.getForObject(
                        java.net.URI.create(href),
                        Map.class
                );

                if (response == null) {
                    throw new IllegalStateException(
                            "Empty paginated response"
                    );
                }

            } else {
                break;
            }
        }

        return records;
    }

    private String stringValue(Object value) {
        return value == null
                ? null : value.toString();
    }

    private Short shortValue(Object value) {
        return value == null
                ? null : Short.valueOf(value.toString());
    }

    private Integer intValue(Object value) {
        return value == null
                ? null : Integer.valueOf(value.toString());
    }
}