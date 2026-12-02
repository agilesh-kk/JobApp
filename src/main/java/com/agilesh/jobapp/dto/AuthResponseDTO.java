package com.agilesh.jobapp.dto;

public record AuthResponseDTO(
        String accessToken,
        String tokenType,
        // Token lifetime in seconds
        long expiresIn) {
}
