package com.agilesh.jobapp;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

// Smoke test: Spring context starts with the H2 test configuration
@SpringBootTest
class JobappApplicationTests {

	@Test
	void contextLoads() {
		// Passes when all beans wire correctly
	}
}
