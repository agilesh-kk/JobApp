package com.agilesh.jobapp.dto.auth;

// Outgoing token pair returned after login or successful refresh
public record TokenResponseDTO(
		String accessToken,
		String refreshToken,
		String tokenType,
		// Access-token lifetime in seconds
		long expiresIn,
		// Refresh-token lifetime in seconds
		long refreshExpiresIn) {
}
