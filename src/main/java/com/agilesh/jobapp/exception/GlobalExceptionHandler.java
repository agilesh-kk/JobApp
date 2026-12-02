package com.agilesh.jobapp.exception;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;

import com.agilesh.jobapp.dto.error.ApiErrorDTO;

// Converts controller/service exceptions into consistent JSON HTTP responses
// Security filter failures (missing/invalid Bearer token) use RestAuthenticationEntryPoint instead
@RestControllerAdvice
public class GlobalExceptionHandler {

	// Bean Validation failures on @Valid request bodies
	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<ApiErrorDTO> handleValidation(
			MethodArgumentNotValidException ex,
			WebRequest request) {
		// Keep the first message per field for a simple client-facing map
		Map<String, String> fieldErrors = new LinkedHashMap<>();
		ex.getBindingResult().getFieldErrors()
				.forEach(error -> fieldErrors.putIfAbsent(error.getField(), error.getDefaultMessage()));

		return ResponseEntity.badRequest().body(buildError(
				HttpStatus.BAD_REQUEST,
				"Validation failed",
				path(request),
				fieldErrors));
	}

	// Malformed JSON bodies that cannot be deserialized
	@ExceptionHandler(HttpMessageNotReadableException.class)
	public ResponseEntity<ApiErrorDTO> handleMalformedBody(
			HttpMessageNotReadableException ex,
			WebRequest request) {
		return ResponseEntity.badRequest().body(buildError(
				HttpStatus.BAD_REQUEST,
				"Malformed request body",
				path(request),
				null));
	}

	// Bad username/password thrown during AuthenticationManager.authenticate()
	@ExceptionHandler(AuthenticationException.class)
	public ResponseEntity<ApiErrorDTO> handleAuthentication(
			AuthenticationException ex,
			WebRequest request) {
		return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(buildError(
				HttpStatus.UNAUTHORIZED,
				"Invalid username or password",
				path(request),
				null));
	}

	@ExceptionHandler(InvalidRefreshTokenException.class)
	public ResponseEntity<ApiErrorDTO> handleInvalidRefreshToken(
			InvalidRefreshTokenException ex,
			WebRequest request) {
		return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(buildError(
				HttpStatus.UNAUTHORIZED,
				ex.getMessage(),
				path(request),
				null));
	}

	// Preserve empty-body 404 responses for missing jobs
	@ExceptionHandler(JobNotFoundException.class)
	public ResponseEntity<Void> handleJobNotFound(JobNotFoundException ex) {
		return ResponseEntity.notFound().build();
	}

	private ApiErrorDTO buildError(
			HttpStatus status,
			String message,
			String path,
			Map<String, String> fieldErrors) {
		return new ApiErrorDTO(
				LocalDateTime.now(),
				status.value(),
				status.getReasonPhrase(),
				message,
				path,
				fieldErrors);
	}

	private String path(WebRequest request) {
		return request.getDescription(false).replace("uri=", "");
	}
}
