package com.agilesh.jobapp.model;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// Stores refresh-token metadata so rotation and logout can revoke issued tokens
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "refresh_token")
public class RefreshToken {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	// Raw refresh JWT string; unique so each token maps to one row
	@Column(nullable = false, unique = true, length = 512)
	private String token;

	// Username that owns this refresh token
	@Column(nullable = false)
	private String username;

	@Column(nullable = false)
	private Instant createdAt;

	// After this instant the token must be rejected even if not revoked
	@Column(nullable = false)
	private Instant expiresAt;

	// Once true, the token cannot be used for refresh again
	@Column(nullable = false)
	private boolean revoked;

	// Optional pointer to the refresh token that replaced this one during rotation
	@Column(length = 512)
	private String replacedByToken;
}
