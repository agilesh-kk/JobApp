package com.agilesh.jobapp.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import com.agilesh.jobapp.dto.JobPostResponseDTO;
import com.agilesh.jobapp.entity.JobPost;
import com.agilesh.jobapp.repository.JobRepository;

@ExtendWith(MockitoExtension.class)
class JobServiceTest {

    @Mock
    private JobRepository jobRepository;

    @InjectMocks
    private JobService jobService;

    @Test
    void getJobById_returnsJob() {
        JobPost job = new JobPost(1, "Java Developer", "Backend role", 2, List.of("Java", "Spring Boot"));
        when(jobRepository.findById(1)).thenReturn(Optional.of(job));

        JobPostResponseDTO result = jobService.getJobById(1);

        assertEquals("Java Developer", result.postProfile());
        assertEquals(2, result.postTechStack().size());
    }

    @Test
    void getJobById_throwsWhenMissing() {
        when(jobRepository.findById(99)).thenReturn(Optional.empty());

        assertThrows(ResponseStatusException.class, () -> jobService.getJobById(99));
    }
}
