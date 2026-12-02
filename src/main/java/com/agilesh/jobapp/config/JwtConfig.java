package com.agilesh.jobapp.config;

import java.util.Base64;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;

import com.agilesh.jobapp.security.jwt.JwtTokenTypeValidator;
import com.agilesh.jobapp.security.jwt.TokenType;
import com.nimbusds.jose.jwk.source.ImmutableSecret;

// Builds the JWT signing key, encoder, and separate access/refresh decoders
@Configuration
public class JwtConfig {

	// Decode the Base64 secret into an HS256 key (must be at least 32 bytes)
	@Bean
	public SecretKey jwtSecretKey(@Value("${app.jwt.secret}") String secret) {
		byte[] keyBytes = Base64.getDecoder().decode(secret);
		if (keyBytes.length < 32) {
			throw new IllegalStateException("app.jwt.secret must decode to at least 32 bytes for HS256");
		}
		return new SecretKeySpec(keyBytes, "HmacSHA256");
	}

	// Signs new JWTs with the shared secret
	@Bean
	public JwtEncoder jwtEncoder(SecretKey jwtSecretKey) {
		return new NimbusJwtEncoder(new ImmutableSecret<>(jwtSecretKey));
	}

	// Validates access tokens used on protected job APIs
	@Bean
	@Primary
	public JwtDecoder accessTokenDecoder(SecretKey jwtSecretKey, @Value("${app.jwt.issuer}") String issuer) {
		return buildDecoder(jwtSecretKey, issuer, TokenType.ACCESS);
	}

	// Validates refresh tokens used only by /api/auth/refresh
	@Bean
	public JwtDecoder refreshTokenDecoder(SecretKey jwtSecretKey, @Value("${app.jwt.issuer}") String issuer) {
		return buildDecoder(jwtSecretKey, issuer, TokenType.REFRESH);
	}

	// Maps the JWT "roles" claim into Spring Security authorities
	@Bean
	public JwtAuthenticationConverter jwtAuthenticationConverter() {
		JwtGrantedAuthoritiesConverter authoritiesConverter = new JwtGrantedAuthoritiesConverter();
		authoritiesConverter.setAuthoritiesClaimName("roles");
		authoritiesConverter.setAuthorityPrefix("");

		JwtAuthenticationConverter converter = new JwtAuthenticationConverter();
		converter.setJwtGrantedAuthoritiesConverter(authoritiesConverter);
		return converter;
	}

	// Shared decoder setup: signature, expiry, issuer, and expected token_type
	private JwtDecoder buildDecoder(SecretKey jwtSecretKey, String issuer, TokenType tokenType) {
		NimbusJwtDecoder decoder = NimbusJwtDecoder.withSecretKey(jwtSecretKey)
				.macAlgorithm(MacAlgorithm.HS256)
				.build();

		OAuth2TokenValidator<Jwt> validator = new DelegatingOAuth2TokenValidator<>(
				JwtValidators.createDefaultWithIssuer(issuer),
				new JwtTokenTypeValidator(tokenType));
		decoder.setJwtValidator(validator);
		return decoder;
	}
}
