package com.agilesh.jobapp.mapper;

import java.util.List;

import org.springframework.stereotype.Component;

import com.agilesh.jobapp.dto.job.JobPostRequestDTO;
import com.agilesh.jobapp.dto.job.JobPostResponseDTO;
import com.agilesh.jobapp.model.JobPost;

// Converts between job API DTOs and the JobPost entity
@Component
public class JobPostMapper {

	// Build a new entity and reuse apply() so field copying stays in one place
	public JobPost toEntity(JobPostRequestDTO request) {
		JobPost job = new JobPost();
		apply(request, job);
		return job;
	}

	// Copy request fields onto an existing entity during create or update
	public void apply(JobPostRequestDTO request, JobPost job) {
		job.setPostProfile(request.postProfile());
		job.setPostDesc(request.postDesc());
		job.setReqExperience(request.reqExperience());
		job.setPostTechStack(request.postTechStack());
	}

	// Convert a persisted entity into the response shape sent to clients
	public JobPostResponseDTO toResponse(JobPost job) {
		return new JobPostResponseDTO(
				job.getPostId(),
				job.getPostProfile(),
				job.getPostDesc(),
				job.getReqExperience(),
				job.getPostTechStack());
	}

	// Map a list of entities for endpoints that return collections
	public List<JobPostResponseDTO> toResponseList(List<JobPost> jobs) {
		return jobs.stream().map(this::toResponse).toList();
	}
}
