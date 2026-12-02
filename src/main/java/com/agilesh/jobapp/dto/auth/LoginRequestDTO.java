package com.agilesh.jobapp.dto.auth;

import jakarta.validation.constraints.NotBlank;

// Incoming login credentials from the client (kept separate from entities)
public record LoginRequestDTO(
		@NotBlank(message = "Username is required")
		String username,

		@NotBlank(message = "Password is required")
		String password) {
}
