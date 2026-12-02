package com.agilesh.jobapp.security.jwt;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

// Creates signed JWTs (signing proves authenticity; it does not encrypt the payload)
@Service
public class JwtTokenService {

	private final JwtEncoder encoder;
	private final long accessExpirationMs;
	private final long refreshExpirationMs;
	private final String issuer;

	public JwtTokenService(
			JwtEncoder encoder,
			@Value("${app.jwt.access-expiration-ms}") long accessExpirationMs,
			@Value("${app.jwt.refresh-expiration-ms}") long refreshExpirationMs,
			@Value("${app.jwt.issuer}") String issuer) {
		this.encoder = encoder;
		this.accessExpirationMs = accessExpirationMs;
		this.refreshExpirationMs = refreshExpirationMs;
		this.issuer = issuer;
	}

	public String generateAccessToken(Authentication authentication) {
		return generate(authentication, TokenType.ACCESS, accessExpirationMs);
	}

	public String generateRefreshToken(Authentication authentication) {
		return generate(authentication, TokenType.REFRESH, refreshExpirationMs);
	}

	// Helpers used when building TokenResponseDTO expiry fields (seconds)
	public long getAccessExpirationSeconds() {
		return accessExpirationMs / 1000;
	}

	public long getRefreshExpirationSeconds() {
		return refreshExpirationMs / 1000;
	}

	public long getRefreshExpirationMillis() {
		return refreshExpirationMs;
	}

	// Shared claim builder for both access and refresh tokens
	private String generate(Authentication authentication, TokenType tokenType, long expirationMs) {
		Instant now = Instant.now();
		List<String> roles = authentication.getAuthorities().stream()
				.map(GrantedAuthority::getAuthority)
				.toList();

		// Claims: iss, iat, exp, sub, jti, roles, token_type
		JwtClaimsSet claims = JwtClaimsSet.builder()
				.issuer(issuer)
				.issuedAt(now)
				.expiresAt(now.plusMillis(expirationMs))
				.subject(authentication.getName())
				.id(UUID.randomUUID().toString())
				.claim("roles", roles)
				.claim("token_type", tokenType.name())
				.build();

		JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
		// Sign with the shared secret and return the compact JWT string
		return encoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
	}
}
