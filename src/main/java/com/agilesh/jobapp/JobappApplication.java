package com.agilesh.jobapp;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// Starts the JobApp Spring Boot application
// Enables auto-configuration and component scanning for this package
@SpringBootApplication
public class JobappApplication {

	public static void main(String[] args) {
		// Bootstraps the Spring context and embedded web server
		SpringApplication.run(JobappApplication.class, args);
	}
}
