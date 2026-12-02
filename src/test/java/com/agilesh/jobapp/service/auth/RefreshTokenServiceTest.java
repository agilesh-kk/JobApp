package com.agilesh.jobapp.service.auth;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.test.util.ReflectionTestUtils;

import com.agilesh.jobapp.dto.auth.TokenResponseDTO;
import com.agilesh.jobapp.exception.InvalidRefreshTokenException;
import com.agilesh.jobapp.model.RefreshToken;
import com.agilesh.jobapp.repository.RefreshTokenRepo;
import com.agilesh.jobapp.security.jwt.JwtTokenService;

// Unit tests for RefreshTokenService using mocked collaborators
@ExtendWith(MockitoExtension.class)
class RefreshTokenServiceTest {

	@Mock
	private JwtTokenService tokenService;

	@Mock
	private RefreshTokenRepo repo;

	@Mock
	private JwtDecoder refreshTokenDecoder;

	@Mock
	private UserDetailsService userDetailsService;

	@InjectMocks
	private RefreshTokenService refreshTokenService;

	private Authentication authentication;

	@BeforeEach
	void setUp() {
		// Ensure the qualified decoder field is the mocked instance
		ReflectionTestUtils.setField(refreshTokenService, "refreshTokenDecoder", refreshTokenDecoder);
		authentication = new UsernamePasswordAuthenticationToken(
				"admin",
				"n/a",
				List.of(new SimpleGrantedAuthority("ROLE_ADMIN")));
	}

	@Test
	void issueTokens_shouldPersistRefreshTokenAndReturnPair() {
		when(tokenService.generateAccessToken(authentication)).thenReturn("access");
		when(tokenService.generateRefreshToken(authentication)).thenReturn("refresh");
		when(tokenService.getAccessExpirationSeconds()).thenReturn(900L);
		when(tokenService.getRefreshExpirationSeconds()).thenReturn(604800L);
		when(tokenService.getRefreshExpirationMillis()).thenReturn(604800000L);
		when(repo.save(any(RefreshToken.class))).thenAnswer(invocation -> invocation.getArgument(0));

		TokenResponseDTO response = refreshTokenService.issueTokens(authentication);

		assertEquals("access", response.accessToken());
		assertEquals("refresh", response.refreshToken());
		assertEquals("Bearer", response.tokenType());
		verify(repo).save(any(RefreshToken.class));
	}

	@Test
	void rotate_shouldRejectInvalidJwt() {
		when(refreshTokenDecoder.decode("bad")).thenThrow(new JwtException("invalid"));

		assertThrows(InvalidRefreshTokenException.class, () -> refreshTokenService.rotate("bad"));
		verify(repo, never()).findByTokenForUpdate(anyString());
	}

	@Test
	void rotate_shouldRejectRevokedToken() {
		Jwt jwt = Jwt.withTokenValue("refresh")
				.header("alg", "HS256")
				.subject("admin")
				.claim("token_type", "REFRESH")
				.build();
		RefreshToken stored = RefreshToken.builder()
				.token("refresh")
				.username("admin")
				.createdAt(Instant.now().minusSeconds(60))
				.expiresAt(Instant.now().plusSeconds(3600))
				.revoked(true)
				.build();

		when(refreshTokenDecoder.decode("refresh")).thenReturn(jwt);
		when(repo.findByTokenForUpdate("refresh")).thenReturn(Optional.of(stored));

		assertThrows(InvalidRefreshTokenException.class, () -> refreshTokenService.rotate("refresh"));
	}

	@Test
	void rotate_shouldIssueNewPairForActiveToken() {
		Jwt jwt = Jwt.withTokenValue("refresh")
				.header("alg", "HS256")
				.subject("admin")
				.claim("token_type", "REFRESH")
				.build();
		RefreshToken stored = RefreshToken.builder()
				.token("refresh")
				.username("admin")
				.createdAt(Instant.now().minusSeconds(60))
				.expiresAt(Instant.now().plusSeconds(3600))
				.revoked(false)
				.build();
		User user = new User("admin", "password", List.of(new SimpleGrantedAuthority("ROLE_ADMIN")));

		when(refreshTokenDecoder.decode("refresh")).thenReturn(jwt);
		when(repo.findByTokenForUpdate("refresh")).thenReturn(Optional.of(stored));
		when(userDetailsService.loadUserByUsername("admin")).thenReturn(user);
		when(tokenService.generateAccessToken(any(Authentication.class))).thenReturn("new-access");
		when(tokenService.generateRefreshToken(any(Authentication.class))).thenReturn("new-refresh");
		when(tokenService.getAccessExpirationSeconds()).thenReturn(900L);
		when(tokenService.getRefreshExpirationSeconds()).thenReturn(604800L);
		when(tokenService.getRefreshExpirationMillis()).thenReturn(604800000L);
		when(repo.save(any(RefreshToken.class))).thenAnswer(invocation -> invocation.getArgument(0));

		TokenResponseDTO response = refreshTokenService.rotate("refresh");

		assertEquals("new-access", response.accessToken());
		assertEquals("new-refresh", response.refreshToken());
		assertEquals(true, stored.isRevoked());
		assertEquals("new-refresh", stored.getReplacedByToken());
	}

	@Test
	void revoke_shouldMarkTokenRevoked() {
		RefreshToken stored = RefreshToken.builder()
				.token("refresh")
				.username("admin")
				.createdAt(Instant.now())
				.expiresAt(Instant.now().plusSeconds(3600))
				.revoked(false)
				.build();
		when(repo.findByToken("refresh")).thenReturn(Optional.of(stored));

		refreshTokenService.revoke("refresh");

		assertEquals(true, stored.isRevoked());
		verify(repo).save(stored);
	}
}
