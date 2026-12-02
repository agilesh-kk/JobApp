package com.agilesh.jobapp.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.agilesh.jobapp.model.RefreshToken;

import jakarta.persistence.LockModeType;

// Database access for persisted refresh tokens
public interface RefreshTokenRepo extends JpaRepository<RefreshToken, Long> {

	// Used by logout to find a token without locking the row
	Optional<RefreshToken> findByToken(String token);

	// Pessimistic lock prevents two concurrent refresh calls from reusing the same token
	@Lock(LockModeType.PESSIMISTIC_WRITE)
	@Query("SELECT r FROM RefreshToken r WHERE r.token = :token")
	Optional<RefreshToken> findByTokenForUpdate(@Param("token") String token);
}
