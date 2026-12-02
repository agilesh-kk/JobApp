package com.agilesh.jobapp.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.agilesh.jobapp.dto.JobPostRequestDTO;
import com.agilesh.jobapp.dto.JobPostResponseDTO;
import com.agilesh.jobapp.service.JobService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/jobs")
@RequiredArgsConstructor
public class JobController {

    private final JobService jobService;

    @GetMapping
    public List<JobPostResponseDTO> getAllJobs() {
        return jobService.getAllJobs();
    }

    @GetMapping("/{id}")
    public JobPostResponseDTO getJobById(@PathVariable Integer id) {
        return jobService.getJobById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public JobPostResponseDTO createJob(@Valid @RequestBody JobPostRequestDTO request) {
        return jobService.createJob(request);
    }

    @PutMapping("/{id}")
    public JobPostResponseDTO updateJob(@PathVariable Integer id,
            @Valid @RequestBody JobPostRequestDTO request) {
        return jobService.updateJob(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteJob(@PathVariable Integer id) {
        jobService.deleteJob(id);
    }
}
