package com.agilesh.jobapp.security;

import java.io.IOException;
import java.time.LocalDateTime;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.server.resource.BearerTokenError;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import com.agilesh.jobapp.dto.error.ApiErrorDTO;

import tools.jackson.databind.ObjectMapper;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

// Writes JSON 401 responses when the security filter rejects a request
// This runs earlier than GlobalExceptionHandler, so it cannot rely on @ExceptionHandler
@Component
public class RestAuthenticationEntryPoint implements AuthenticationEntryPoint {

	private final ObjectMapper objectMapper;

	public RestAuthenticationEntryPoint(ObjectMapper objectMapper) {
		this.objectMapper = objectMapper;
	}

	@Override
	public void commence(
			HttpServletRequest request,
			HttpServletResponse response,
			AuthenticationException authException) throws IOException {
		response.setStatus(HttpStatus.UNAUTHORIZED.value());
		response.setContentType(MediaType.APPLICATION_JSON_VALUE);
		response.setHeader("WWW-Authenticate", bearerHeader(authException));

		ApiErrorDTO body = new ApiErrorDTO(
				LocalDateTime.now(),
				HttpStatus.UNAUTHORIZED.value(),
				HttpStatus.UNAUTHORIZED.getReasonPhrase(),
				"Authentication required",
				request.getRequestURI(),
				null);

		objectMapper.writeValue(response.getOutputStream(), body);
	}

	// Prefer a standard Bearer challenge when OAuth2 reports a token error
	private String bearerHeader(AuthenticationException authException) {
		if (authException instanceof OAuth2AuthenticationException oauthEx
				&& oauthEx.getError() instanceof BearerTokenError bearerError) {
			return String.format(
					"Bearer error=\"%s\", error_description=\"%s\"",
					bearerError.getErrorCode(),
					bearerError.getDescription() == null ? "Invalid token" : bearerError.getDescription());
		}
		return "Bearer";
	}
}
