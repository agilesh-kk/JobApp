package com.agilesh.jobapp.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import com.agilesh.jobapp.dto.job.JobPostRequestDTO;
import com.agilesh.jobapp.dto.job.JobPostResponseDTO;
import com.agilesh.jobapp.exception.JobNotFoundException;
import com.agilesh.jobapp.service.job.JobService;

// Controller-layer tests with JobService mocked and Spring Security enabled
@SpringBootTest
class JobControllerTest {

	@Autowired
	private WebApplicationContext context;

	private MockMvc mockMvc;

	// Replace the real JobService so these tests focus on HTTP behavior
	@MockitoBean
	private JobService jobService;

	@BeforeEach
	void setup() {
		mockMvc = MockMvcBuilders.webAppContextSetup(context)
				.apply(springSecurity())
				.build();
	}

	@Test
	@WithMockUser(username = "admin", roles = "ADMIN")
	void getAllJobs_shouldReturnOk() throws Exception {
		// Arrange
		when(jobService.getAllJobs()).thenReturn(List.of(
				new JobPostResponseDTO(1, "Java Developer", "Backend role", 2, List.of("Java"))));

		// Act + Assert
		mockMvc.perform(get("/api/jobs"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[0].postProfile").value("Java Developer"));
	}

	@Test
	void getAllJobs_shouldReturnUnauthorizedWithoutAuth() throws Exception {
		mockMvc.perform(get("/api/jobs"))
				.andExpect(status().isUnauthorized());
	}

	@Test
	@WithMockUser(username = "admin", roles = "ADMIN")
	void getJobById_shouldReturnOk() throws Exception {
		when(jobService.getJobById(1)).thenReturn(
				new JobPostResponseDTO(1, "Java Developer", "Backend role", 2, List.of("Java")));

		mockMvc.perform(get("/api/jobs/1"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.postId").value(1));
	}

	@Test
	@WithMockUser(username = "admin", roles = "ADMIN")
	void getJobById_shouldReturnNotFound() throws Exception {
		when(jobService.getJobById(99)).thenThrow(new JobNotFoundException(99));

		mockMvc.perform(get("/api/jobs/99"))
				.andExpect(status().isNotFound());
	}

	@Test
	@WithMockUser(username = "admin", roles = "ADMIN")
	void addJob_shouldReturnCreated() throws Exception {
		when(jobService.addJob(any(JobPostRequestDTO.class))).thenReturn(
				new JobPostResponseDTO(1, "Java Developer", "Backend role", 2, List.of("Java")));

		mockMvc.perform(post("/api/jobs")
						.contentType(MediaType.APPLICATION_JSON)
						.content(validJobBody()))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.postProfile").value("Java Developer"));
	}

	@Test
	@WithMockUser(username = "admin", roles = "ADMIN")
	void addJob_shouldReturnBadRequestWhenInvalid() throws Exception {
		String body = """
				{
				  "postProfile": "",
				  "postDesc": "",
				  "reqExperience": -1,
				  "postTechStack": []
				}
				""";

		mockMvc.perform(post("/api/jobs")
						.contentType(MediaType.APPLICATION_JSON)
						.content(body))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.fieldErrors.postProfile").exists());
	}

	@Test
	@WithMockUser(username = "admin", roles = "ADMIN")
	void addJob_shouldReturnBadRequestWhenExperienceMissing() throws Exception {
		String body = """
				{
				  "postProfile": "Java Developer",
				  "postDesc": "Backend role",
				  "postTechStack": ["Java"]
				}
				""";

		mockMvc.perform(post("/api/jobs")
						.contentType(MediaType.APPLICATION_JSON)
						.content(body))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.fieldErrors.reqExperience").exists());
	}

	@Test
	@WithMockUser(username = "admin", roles = "ADMIN")
	void updateJob_shouldReturnOk() throws Exception {
		when(jobService.updateJob(eq(1), any(JobPostRequestDTO.class))).thenReturn(
				new JobPostResponseDTO(1, "Senior Java Developer", "Lead role", 5, List.of("Java")));

		mockMvc.perform(put("/api/jobs/1")
						.contentType(MediaType.APPLICATION_JSON)
						.content(validJobBody()))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.postProfile").value("Senior Java Developer"));
	}

	@Test
	@WithMockUser(username = "admin", roles = "ADMIN")
	void updateJob_shouldReturnNotFoundWhenMissing() throws Exception {
		when(jobService.updateJob(eq(99), any(JobPostRequestDTO.class)))
				.thenThrow(new JobNotFoundException(99));

		mockMvc.perform(put("/api/jobs/99")
						.contentType(MediaType.APPLICATION_JSON)
						.content(validJobBody()))
				.andExpect(status().isNotFound());
	}

	@Test
	@WithMockUser(username = "admin", roles = "ADMIN")
	void deleteJob_shouldReturnNoContent() throws Exception {
		doNothing().when(jobService).deleteJob(1);

		mockMvc.perform(delete("/api/jobs/1"))
				.andExpect(status().isNoContent());
	}

	@Test
	@WithMockUser(username = "admin", roles = "ADMIN")
	void deleteJob_shouldReturnNotFoundWhenMissing() throws Exception {
		doThrow(new JobNotFoundException(99)).when(jobService).deleteJob(99);

		mockMvc.perform(delete("/api/jobs/99"))
				.andExpect(status().isNotFound());
	}

	private String validJobBody() {
		return """
				{
				  "postProfile": "Java Developer",
				  "postDesc": "Backend role",
				  "reqExperience": 2,
				  "postTechStack": ["Java"]
				}
				""";
	}
}
