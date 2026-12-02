package com.agilesh.jobapp.dto.auth;

import jakarta.validation.constraints.NotBlank;

// Body for refresh and logout requests that carry a refresh token
public record RefreshTokenRequestDTO(
		@NotBlank(message = "Refresh token is required")
		String refreshToken) {
}
