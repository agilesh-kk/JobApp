package com.agilesh.jobapp.exception;

// Thrown when a refresh token is missing, expired, revoked, or the wrong type
public class InvalidRefreshTokenException extends RuntimeException {

	public InvalidRefreshTokenException(String message) {
		super(message);
	}
}
