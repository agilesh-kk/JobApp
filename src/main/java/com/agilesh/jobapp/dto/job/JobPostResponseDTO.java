package com.agilesh.jobapp.dto.job;

import java.util.List;

// Outgoing job details returned by the API (includes the generated postId)
public record JobPostResponseDTO(
		Integer postId,
		String postProfile,
		String postDesc,
		Integer reqExperience,
		List<String> postTechStack) {
}
