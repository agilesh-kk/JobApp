package com.agilesh.jobapp.security.jwt;

import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jwt.Jwt;

// Ensures a JWT carries the expected token_type claim (ACCESS or REFRESH)
public class JwtTokenTypeValidator implements OAuth2TokenValidator<Jwt> {

	private final TokenType expectedType;

	public JwtTokenTypeValidator(TokenType expectedType) {
		this.expectedType = expectedType;
	}

	@Override
	public OAuth2TokenValidatorResult validate(Jwt token) {
		// Access tokens must not be accepted by refresh; refresh tokens must not call job APIs
		if (expectedType.name().equals(token.getClaim("token_type"))) {
			return OAuth2TokenValidatorResult.success();
		}
		OAuth2Error error = new OAuth2Error(
				"invalid_token",
				"Expected " + expectedType.name() + " token",
				null);
		return OAuth2TokenValidatorResult.failure(error);
	}
}
