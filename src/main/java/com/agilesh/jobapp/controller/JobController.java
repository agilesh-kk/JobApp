package com.agilesh.jobapp.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.agilesh.jobapp.dto.job.JobPostRequestDTO;
import com.agilesh.jobapp.dto.job.JobPostResponseDTO;
import com.agilesh.jobapp.service.job.JobService;

import jakarta.validation.Valid;

// Handles HTTP requests for job CRUD operations under /api/jobs
@RestController
@RequestMapping("/api/jobs")
public class JobController {

	private final JobService jobService;

	public JobController(JobService jobService) {
		this.jobService = jobService;
	}

	// Return every job currently stored in the database
	@GetMapping
	public List<JobPostResponseDTO> getAllJobs() {
		return jobService.getAllJobs();
	}

	// Look up one job using the ID from the URL path
	@GetMapping("/{id}")
	public JobPostResponseDTO getJobById(@PathVariable int id) {
		return jobService.getJobById(id);
	}

	// Validate the request body and create a new job (HTTP 201)
	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public JobPostResponseDTO addJob(@Valid @RequestBody JobPostRequestDTO request) {
		return jobService.addJob(request);
	}

	// Replace the fields of an existing job identified by ID
	@PutMapping("/{id}")
	public JobPostResponseDTO updateJob(
			@PathVariable int id,
			@Valid @RequestBody JobPostRequestDTO request) {
		return jobService.updateJob(id, request);
	}

	// Delete the job or let JobNotFoundException become HTTP 404
	@DeleteMapping("/{id}")
	public ResponseEntity<Void> deleteJob(@PathVariable int id) {
		jobService.deleteJob(id);
		return ResponseEntity.noContent().build();
	}
}
