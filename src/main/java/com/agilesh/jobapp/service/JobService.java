package com.agilesh.jobapp.service;

import java.util.ArrayList;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.agilesh.jobapp.dto.JobPostRequestDTO;
import com.agilesh.jobapp.dto.JobPostResponseDTO;
import com.agilesh.jobapp.entity.JobPost;
import com.agilesh.jobapp.repository.JobRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class JobService {

    private final JobRepository jobRepository;

    @Transactional(readOnly = true)
    public List<JobPostResponseDTO> getAllJobs() {
        return jobRepository.findAll().stream().map(JobPostResponseDTO::from).toList();
    }

    @Transactional(readOnly = true)
    public JobPostResponseDTO getJobById(Integer id) {
        return JobPostResponseDTO.from(findJob(id));
    }

    @Transactional
    public JobPostResponseDTO createJob(JobPostRequestDTO request) {
        JobPost job = new JobPost();
        copyFields(request, job);
        return JobPostResponseDTO.from(jobRepository.save(job));
    }

    @Transactional
    public JobPostResponseDTO updateJob(Integer id, JobPostRequestDTO request) {
        JobPost job = findJob(id);
        copyFields(request, job);
        return JobPostResponseDTO.from(jobRepository.save(job));
    }

    @Transactional
    public void deleteJob(Integer id) {
        jobRepository.delete(findJob(id));
    }

    // Same lookup for get / update / delete, so a missing id always gives the same 404
    private JobPost findJob(Integer id) {
        return jobRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Job not found with id: " + id));
    }

    private void copyFields(JobPostRequestDTO request, JobPost job) {
        job.setPostProfile(request.postProfile());
        job.setPostDesc(request.postDesc());
        job.setReqExperience(request.reqExperience());
        job.setPostTechStack(new ArrayList<>(request.postTechStack()));
    }
}
