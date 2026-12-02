package com.agilesh.jobapp.dto.job;

import java.util.List;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

// Validates the data required to create or update a job
public record JobPostRequestDTO(
		@NotBlank(message = "Post profile is required")
		String postProfile,

		@NotBlank(message = "Post description is required")
		@Size(max = 1000, message = "Post description must be at most 1000 characters")
		String postDesc,

		@NotNull(message = "Experience is required")
		@Min(value = 0, message = "Experience must be 0 or more")
		Integer reqExperience,

		@NotEmpty(message = "At least one tech stack is required")
		List<@NotBlank(message = "Tech stack entry must not be blank") String> postTechStack) {
}
