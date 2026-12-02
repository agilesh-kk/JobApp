package com.agilesh.jobapp.controller;

import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import com.jayway.jsonpath.JsonPath;

// Integration tests for login, refresh, logout, and JWT-protected access
@SpringBootTest
class AuthControllerTest {

	private static final String LOGIN_BODY = """
			{
			  "username": "admin",
			  "password": "admin123"
			}
			""";

	@Autowired
	private WebApplicationContext context;

	private MockMvc mockMvc;

	@BeforeEach
	void setup() {
		// MockMvc with Spring Security filters enabled
		mockMvc = MockMvcBuilders.webAppContextSetup(context)
				.apply(springSecurity())
				.build();
	}

	@Test
	void login_shouldReturnAccessAndRefreshTokens() throws Exception {
		// Act + Assert: successful login returns a full token pair
		mockMvc.perform(post("/api/auth/login")
						.contentType(MediaType.APPLICATION_JSON)
						.content(LOGIN_BODY))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.accessToken").isNotEmpty())
				.andExpect(jsonPath("$.refreshToken").isNotEmpty())
				.andExpect(jsonPath("$.tokenType").value("Bearer"))
				.andExpect(jsonPath("$.expiresIn").value(900))
				.andExpect(jsonPath("$.refreshExpiresIn").value(604800));
	}

	@Test
	void login_shouldReturnUnauthorizedWithInvalidCredentials() throws Exception {
		String body = """
				{
				  "username": "admin",
				  "password": "wrong-password"
				}
				""";

		mockMvc.perform(post("/api/auth/login")
						.contentType(MediaType.APPLICATION_JSON)
						.content(body))
				.andExpect(status().isUnauthorized());
	}

	@Test
	void login_shouldReturnBadRequestWhenFieldsMissing() throws Exception {
		String body = """
				{
				  "username": "",
				  "password": ""
				}
				""";

		mockMvc.perform(post("/api/auth/login")
						.contentType(MediaType.APPLICATION_JSON)
						.content(body))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.fieldErrors.username").exists());
	}

	@Test
	void protectedEndpoint_shouldBeAccessibleWithAccessToken() throws Exception {
		String accessToken = tokenFrom(login(), "accessToken");

		mockMvc.perform(get("/api/jobs").header("Authorization", "Bearer " + accessToken))
				.andExpect(status().isOk());
	}

	@Test
	void protectedEndpoint_shouldRejectRefreshToken() throws Exception {
		// Refresh tokens must not authorize job APIs
		String refreshToken = tokenFrom(login(), "refreshToken");

		mockMvc.perform(get("/api/jobs").header("Authorization", "Bearer " + refreshToken))
				.andExpect(status().isUnauthorized());
	}

	@Test
	void refresh_shouldRotateAndIssueNewTokens() throws Exception {
		String firstRefresh = tokenFrom(login(), "refreshToken");

		MvcResult result = mockMvc.perform(post("/api/auth/refresh")
						.contentType(MediaType.APPLICATION_JSON)
						.content(refreshBody(firstRefresh)))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.accessToken").isNotEmpty())
				.andExpect(jsonPath("$.refreshToken").isNotEmpty())
				.andReturn();

		String secondRefresh = tokenFrom(result, "refreshToken");
		assertNotEquals(firstRefresh, secondRefresh);

		// Old refresh token is revoked after rotation
		mockMvc.perform(post("/api/auth/refresh")
						.contentType(MediaType.APPLICATION_JSON)
						.content(refreshBody(firstRefresh)))
				.andExpect(status().isUnauthorized());
	}

	@Test
	void refresh_shouldRejectAccessToken() throws Exception {
		String accessToken = tokenFrom(login(), "accessToken");

		mockMvc.perform(post("/api/auth/refresh")
						.contentType(MediaType.APPLICATION_JSON)
						.content(refreshBody(accessToken)))
				.andExpect(status().isUnauthorized());
	}

	@Test
	void refresh_shouldRejectRevokedTokenAfterLogout() throws Exception {
		String refreshToken = tokenFrom(login(), "refreshToken");

		mockMvc.perform(post("/api/auth/logout")
						.contentType(MediaType.APPLICATION_JSON)
						.content(refreshBody(refreshToken)))
				.andExpect(status().isNoContent());

		mockMvc.perform(post("/api/auth/refresh")
						.contentType(MediaType.APPLICATION_JSON)
						.content(refreshBody(refreshToken)))
				.andExpect(status().isUnauthorized());
	}

	private MvcResult login() throws Exception {
		return mockMvc.perform(post("/api/auth/login")
						.contentType(MediaType.APPLICATION_JSON)
						.content(LOGIN_BODY))
				.andExpect(status().isOk())
				.andReturn();
	}

	private String tokenFrom(MvcResult result, String field) throws Exception {
		return JsonPath.read(result.getResponse().getContentAsString(StandardCharsets.UTF_8), "$." + field);
	}

	private String refreshBody(String refreshToken) {
		return "{\"refreshToken\":\"" + refreshToken + "\"}";
	}
}
