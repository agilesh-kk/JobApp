package com.agilesh.jobapp.dto.error;

import java.time.LocalDateTime;
import java.util.Map;

// Standard JSON error body returned by controllers and the auth entry point
public record ApiErrorDTO(
		LocalDateTime timestamp,
		int status,
		String error,
		String message,
		String path,
		// Field-level validation messages, or null when not applicable
		Map<String, String> fieldErrors) {
}
