package com.agilesh.jobapp.config;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;

import com.agilesh.jobapp.security.RestAuthenticationEntryPoint;

// Defines which HTTP endpoints are public and which require a JWT access token
@Configuration
public class SecurityConfig {

	@Bean
	public SecurityFilterChain securityFilterChain(
			HttpSecurity http,
			RestAuthenticationEntryPoint authenticationEntryPoint,
			JwtAuthenticationConverter jwtAuthenticationConverter,
			@Qualifier("accessTokenDecoder") JwtDecoder accessTokenDecoder) throws Exception {
		http
				// Bearer-token APIs do not use browser cookies, so CSRF is disabled
				.csrf(AbstractHttpConfigurer::disable)
				.httpBasic(AbstractHttpConfigurer::disable)
				.formLogin(AbstractHttpConfigurer::disable)
				.logout(AbstractHttpConfigurer::disable)
				// Do not create server-side sessions for JWT authentication
				.sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
				.authorizeHttpRequests(auth -> auth
						// Login, refresh, and logout stay reachable without an access token
						.requestMatchers(
								"/error",
								"/api/auth/login",
								"/api/auth/refresh",
								"/api/auth/logout")
						.permitAll()
						// All remaining endpoints, including /api/jobs, require authentication
						.anyRequest().authenticated())
				// Validate Authorization: Bearer <accessToken> using the access-token decoder
				.oauth2ResourceServer(oauth2 -> oauth2
						.jwt(jwt -> jwt
								.decoder(accessTokenDecoder)
								.jwtAuthenticationConverter(jwtAuthenticationConverter))
						.authenticationEntryPoint(authenticationEntryPoint))
				.exceptionHandling(ex -> ex
						.authenticationEntryPoint(authenticationEntryPoint)
						// Return JSON 401 instead of a default 403 for unauthenticated API calls
						.accessDeniedHandler((request, response, accessDeniedException) ->
								authenticationEntryPoint.commence(request, response, null)));

		return http.build();
	}
}
