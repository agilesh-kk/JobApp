package com.agilesh.jobapp.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.agilesh.jobapp.dto.auth.LoginRequestDTO;
import com.agilesh.jobapp.dto.auth.RefreshTokenRequestDTO;
import com.agilesh.jobapp.dto.auth.TokenResponseDTO;
import com.agilesh.jobapp.service.auth.AuthService;
import com.agilesh.jobapp.service.auth.RefreshTokenService;

import jakarta.validation.Valid;

// Exposes login, refresh, and logout HTTP endpoints under /api/auth
@RestController
@RequestMapping("/api/auth")
public class AuthController {

	private final AuthService authService;
	private final RefreshTokenService refreshTokenService;

	// Controllers depend on services; they do not talk to the database directly
	public AuthController(AuthService authService, RefreshTokenService refreshTokenService) {
		this.authService = authService;
		this.refreshTokenService = refreshTokenService;
	}

	// Authenticate credentials and return a new access/refresh token pair
	@PostMapping("/login")
	public ResponseEntity<TokenResponseDTO> login(@Valid @RequestBody LoginRequestDTO request) {
		return ResponseEntity.ok(authService.login(request));
	}

	// Exchange a valid refresh token for a rotated token pair
	@PostMapping("/refresh")
	public ResponseEntity<TokenResponseDTO> refresh(@Valid @RequestBody RefreshTokenRequestDTO request) {
		return ResponseEntity.ok(refreshTokenService.rotate(request.refreshToken()));
	}

	// Revoke the refresh token when present; always return 204 (idempotent logout)
	@PostMapping("/logout")
	public ResponseEntity<Void> logout(@RequestBody(required = false) RefreshTokenRequestDTO request) {
		if (request != null) {
			refreshTokenService.revoke(request.refreshToken());
		}
		return ResponseEntity.noContent().build();
	}
}
