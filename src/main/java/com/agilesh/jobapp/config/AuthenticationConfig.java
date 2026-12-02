package com.agilesh.jobapp.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;

// Configures username/password authentication for the in-memory admin user
@Configuration
public class AuthenticationConfig {

	// Hashes passwords with BCrypt before storage and during login checks
	@Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}

	// Loads the single admin account used for login (no User table in this project)
	@Bean
	public UserDetailsService userDetailsService(
			PasswordEncoder passwordEncoder,
			@Value("${app.security.username}") String username,
			@Value("${app.security.password}") String password) {
		return new InMemoryUserDetailsManager(
				User.withUsername(username)
						.password(passwordEncoder.encode(password))
						.roles("ADMIN")
						.build());
	}

	// Exposes AuthenticationManager so AuthService can verify login credentials
	@Bean
	public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration)
			throws Exception {
		return configuration.getAuthenticationManager();
	}
}
