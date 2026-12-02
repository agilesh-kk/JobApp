package com.agilesh.jobapp.service.job;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.Spy;

import com.agilesh.jobapp.dto.job.JobPostRequestDTO;
import com.agilesh.jobapp.dto.job.JobPostResponseDTO;
import com.agilesh.jobapp.exception.JobNotFoundException;
import com.agilesh.jobapp.mapper.JobPostMapper;
import com.agilesh.jobapp.model.JobPost;
import com.agilesh.jobapp.repository.JobRepo;

// Unit tests for JobService CRUD behavior with a mocked repository
class JobServiceTest {

	@Mock
	private JobRepo repo;

	@Spy
	private JobPostMapper mapper = new JobPostMapper();

	@InjectMocks
	private JobService service;

	private JobPost sampleJob;
	private JobPostRequestDTO sampleRequest;

	@BeforeEach
	void setUp() {
		MockitoAnnotations.openMocks(this);
		sampleJob = new JobPost(1, "Java Developer", "Backend role", 2, List.of("Java", "Spring Boot"));
		sampleRequest = new JobPostRequestDTO("Java Developer", "Backend role", 2, List.of("Java"));
	}

	@Test
	void getAllJobs_shouldReturnJobs() {
		when(repo.findAll()).thenReturn(List.of(sampleJob));

		List<JobPostResponseDTO> jobs = service.getAllJobs();

		assertEquals(1, jobs.size());
		assertEquals("Java Developer", jobs.get(0).postProfile());
		assertEquals(1, jobs.get(0).postId());
	}

	@Test
	void getJobById_shouldReturnJob() {
		when(repo.findById(1)).thenReturn(Optional.of(sampleJob));

		JobPostResponseDTO job = service.getJobById(1);

		assertEquals(1, job.postId());
		assertEquals("Java Developer", job.postProfile());
	}

	@Test
	void getJobById_shouldThrowWhenMissing() {
		when(repo.findById(99)).thenReturn(Optional.empty());

		assertThrows(JobNotFoundException.class, () -> service.getJobById(99));
	}

	@Test
	void addJob_shouldSaveJob() {
		when(repo.save(any(JobPost.class))).thenReturn(sampleJob);

		JobPostResponseDTO saved = service.addJob(sampleRequest);

		assertEquals("Java Developer", saved.postProfile());
		verify(repo).save(any(JobPost.class));
	}

	@Test
	void updateJob_shouldUpdateExistingJob() {
		when(repo.findById(1)).thenReturn(Optional.of(sampleJob));
		when(repo.save(any(JobPost.class))).thenAnswer(invocation -> invocation.getArgument(0));

		JobPostRequestDTO update = new JobPostRequestDTO(
				"Senior Java Developer", "Lead role", 5, List.of("Java", "Docker"));

		JobPostResponseDTO updated = service.updateJob(1, update);

		assertEquals("Senior Java Developer", updated.postProfile());
		assertEquals(5, updated.reqExperience());
		verify(repo).save(sampleJob);
	}

	@Test
	void updateJob_shouldThrowWhenMissing() {
		when(repo.findById(99)).thenReturn(Optional.empty());

		assertThrows(JobNotFoundException.class, () -> service.updateJob(99, sampleRequest));
		verify(repo, never()).save(any(JobPost.class));
	}

	@Test
	void deleteJob_shouldDeleteExistingJob() {
		when(repo.findById(1)).thenReturn(Optional.of(sampleJob));

		service.deleteJob(1);

		verify(repo).delete(sampleJob);
	}

	@Test
	void deleteJob_shouldThrowWhenMissing() {
		when(repo.findById(99)).thenReturn(Optional.empty());

		assertThrows(JobNotFoundException.class, () -> service.deleteJob(99));
		verify(repo, never()).delete(any(JobPost.class));
	}
}
