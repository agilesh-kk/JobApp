package com.agilesh.jobapp.security.jwt;

// Distinguishes short-lived access JWTs from longer-lived refresh JWTs
public enum TokenType {
	ACCESS,
	REFRESH
}
