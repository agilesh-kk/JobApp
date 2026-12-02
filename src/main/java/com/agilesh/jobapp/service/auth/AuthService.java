package com.agilesh.jobapp.service.auth;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import com.agilesh.jobapp.dto.auth.LoginRequestDTO;
import com.agilesh.jobapp.dto.auth.TokenResponseDTO;

// Coordinates login: verify credentials, then issue JWT tokens
@Service
public class AuthService {

	private final AuthenticationManager authenticationManager;
	private final RefreshTokenService refreshTokenService;

	public AuthService(AuthenticationManager authenticationManager, RefreshTokenService refreshTokenService) {
		this.authenticationManager = authenticationManager;
		this.refreshTokenService = refreshTokenService;
	}

	// Check username/password, then create access and refresh tokens
	public TokenResponseDTO login(LoginRequestDTO request) {
		// AuthenticationManager uses UserDetailsService + PasswordEncoder internally
		Authentication authentication = authenticationManager.authenticate(
				new UsernamePasswordAuthenticationToken(request.username(), request.password()));
		return refreshTokenService.issueTokens(authentication);
	}
}
