package com.agilesh.jobapp.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.agilesh.jobapp.entity.JobPost;

public interface JobRepository extends JpaRepository<JobPost, Integer> {
}
