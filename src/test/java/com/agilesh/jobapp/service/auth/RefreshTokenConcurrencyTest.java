package com.agilesh.jobapp.service.auth;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import com.agilesh.jobapp.dto.auth.TokenResponseDTO;

// Ensures only one concurrent rotate() call can succeed for the same refresh token
@SpringBootTest
class RefreshTokenConcurrencyTest {

	@Autowired
	private RefreshTokenService refreshTokenService;

	@Test
	void rotate_shouldAllowOnlyOneConcurrentReuse() throws Exception {
		// Arrange: issue a real refresh token against the H2 test database
		TokenResponseDTO issued = refreshTokenService.issueTokens(
				new UsernamePasswordAuthenticationToken(
						"admin",
						"n/a",
						java.util.List.of(new SimpleGrantedAuthority("ROLE_ADMIN"))));

		String refreshToken = issued.refreshToken();
		CountDownLatch start = new CountDownLatch(1);
		AtomicInteger successCount = new AtomicInteger();
		AtomicInteger failureCount = new AtomicInteger();

		Runnable attempt = () -> {
			try {
				start.await();
				refreshTokenService.rotate(refreshToken);
				successCount.incrementAndGet();
			} catch (Exception ex) {
				failureCount.incrementAndGet();
			}
		};

		// Act: race two rotations on the same token
		Thread first = new Thread(attempt);
		Thread second = new Thread(attempt);
		first.start();
		second.start();
		start.countDown();
		first.join();
		second.join();

		// Assert: exactly one winner because of the pessimistic lock
		assertEquals(1, successCount.get());
		assertEquals(1, failureCount.get());
	}
}
