package com.agilesh.jobapp.controller;

import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

// Verifies JWT expiry and issuer validation reject bad access tokens
@SpringBootTest
class JwtSecurityIntegrationTest {

	@Autowired
	private WebApplicationContext context;

	@Autowired
	private JwtEncoder jwtEncoder;

	private MockMvc mockMvc;

	@BeforeEach
	void setup() {
		mockMvc = MockMvcBuilders.webAppContextSetup(context)
				.apply(springSecurity())
				.build();
	}

	@Test
	void jobs_shouldRejectExpiredAccessToken() throws Exception {
		String token = encodeAccessToken("jobapp", Instant.now().minusSeconds(3600), Instant.now().minusSeconds(1800));

		mockMvc.perform(get("/api/jobs").header("Authorization", "Bearer " + token))
				.andExpect(status().isUnauthorized());
	}

	@Test
	void jobs_shouldRejectInvalidIssuer() throws Exception {
		String token = encodeAccessToken("wrong-issuer", Instant.now(), Instant.now().plusSeconds(900));

		mockMvc.perform(get("/api/jobs").header("Authorization", "Bearer " + token))
				.andExpect(status().isUnauthorized());
	}

	// Build a signed access JWT with controllable issuer and timestamps
	private String encodeAccessToken(String issuer, Instant issuedAt, Instant expiresAt) {
		JwtClaimsSet claims = JwtClaimsSet.builder()
				.issuer(issuer)
				.issuedAt(issuedAt)
				.expiresAt(expiresAt)
				.subject("admin")
				.claim("roles", List.of("ROLE_ADMIN"))
				.claim("token_type", "ACCESS")
				.build();
		return jwtEncoder.encode(JwtEncoderParameters.from(JwsHeader.with(MacAlgorithm.HS256).build(), claims))
				.getTokenValue();
	}
}
