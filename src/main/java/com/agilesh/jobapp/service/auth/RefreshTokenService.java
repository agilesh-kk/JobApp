package com.agilesh.jobapp.service.auth;

import java.time.Instant;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.agilesh.jobapp.dto.auth.TokenResponseDTO;
import com.agilesh.jobapp.exception.InvalidRefreshTokenException;
import com.agilesh.jobapp.model.RefreshToken;
import com.agilesh.jobapp.repository.RefreshTokenRepo;
import com.agilesh.jobapp.security.jwt.JwtTokenService;

// Issues, rotates, and revokes refresh tokens stored in MySQL
// Access tokens stay short-lived; refresh tokens can obtain new pairs until revoked
@Service
public class RefreshTokenService {

	private final JwtTokenService tokenService;
	private final RefreshTokenRepo repo;
	private final JwtDecoder refreshTokenDecoder;
	private final UserDetailsService userDetailsService;

	public RefreshTokenService(
			JwtTokenService tokenService,
			RefreshTokenRepo repo,
			@Qualifier("refreshTokenDecoder") JwtDecoder refreshTokenDecoder,
			UserDetailsService userDetailsService) {
		this.tokenService = tokenService;
		this.repo = repo;
		this.refreshTokenDecoder = refreshTokenDecoder;
		this.userDetailsService = userDetailsService;
	}

	// Create a fresh access/refresh pair after successful login
	@Transactional
	public TokenResponseDTO issueTokens(Authentication authentication) {
		return createTokenPair(authentication);
	}

	// Rotate: validate old refresh token, revoke it, and issue a replacement pair
	@Transactional
	public TokenResponseDTO rotate(String rawRefreshToken) {
		Jwt jwt = decodeRefreshToken(rawRefreshToken);
		RefreshToken stored = requireActiveToken(rawRefreshToken, jwt.getSubject());

		// Rebuild Authentication from the username stored in the JWT subject
		UserDetails user = userDetailsService.loadUserByUsername(jwt.getSubject());
		Authentication authentication = new UsernamePasswordAuthenticationToken(
				user, null, user.getAuthorities());

		TokenResponseDTO response = createTokenPair(authentication);

		// Mark the previous refresh token as used so it cannot be reused
		stored.setRevoked(true);
		stored.setReplacedByToken(response.refreshToken());
		repo.save(stored);

		return response;
	}

	// Logout revokes the refresh token; existing access JWTs remain valid until they expire
	@Transactional
	public void revoke(String rawRefreshToken) {
		if (rawRefreshToken == null || rawRefreshToken.isBlank()) {
			return;
		}
		repo.findByToken(rawRefreshToken).ifPresent(token -> {
			token.setRevoked(true);
			repo.save(token);
		});
	}

	// Shared helper that signs both tokens and persists the refresh token
	private TokenResponseDTO createTokenPair(Authentication authentication) {
		String accessToken = tokenService.generateAccessToken(authentication);
		String refreshToken = tokenService.generateRefreshToken(authentication);
		persist(refreshToken, authentication.getName());
		return new TokenResponseDTO(
				accessToken,
				refreshToken,
				"Bearer",
				tokenService.getAccessExpirationSeconds(),
				tokenService.getRefreshExpirationSeconds());
	}

	// Reject tokens that are not valid refresh JWTs
	private Jwt decodeRefreshToken(String rawRefreshToken) {
		try {
			return refreshTokenDecoder.decode(rawRefreshToken);
		} catch (JwtException | IllegalArgumentException ex) {
			throw new InvalidRefreshTokenException("Invalid or expired refresh token");
		}
	}

	// Load the DB row under a write lock and confirm it is still usable
	private RefreshToken requireActiveToken(String rawRefreshToken, String subject) {
		RefreshToken stored = repo.findByTokenForUpdate(rawRefreshToken)
				.orElseThrow(() -> new InvalidRefreshTokenException("Refresh token is not recognized"));

		if (stored.isRevoked() || stored.getExpiresAt().isBefore(Instant.now())) {
			throw new InvalidRefreshTokenException("Refresh token is no longer valid");
		}
		// Guard against a token being used for a different account
		if (!stored.getUsername().equals(subject)) {
			throw new InvalidRefreshTokenException("Refresh token subject mismatch");
		}
		return stored;
	}

	// Save the refresh JWT so rotation and logout can find it later
	private void persist(String token, String username) {
		Instant now = Instant.now();
		repo.save(RefreshToken.builder()
				.token(token)
				.username(username)
				.createdAt(now)
				.expiresAt(now.plusMillis(tokenService.getRefreshExpirationMillis()))
				.revoked(false)
				.build());
	}
}
