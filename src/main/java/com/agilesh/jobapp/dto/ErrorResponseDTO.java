package com.agilesh.jobapp.dto;

import java.time.LocalDateTime;
import java.util.Map;

// One error format for the whole API
public record ErrorResponseDTO(
        LocalDateTime timestamp,
        int status,
        String error,
        String message,
        String path,
        // Only filled for validation errors, otherwise null
        Map<String, String> fieldErrors) {
}
