package com.agilesh.jobapp.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.agilesh.jobapp.model.JobPost;

// JpaRepository provides CRUD helpers for JobPost entities with Integer IDs
public interface JobRepo extends JpaRepository<JobPost, Integer> {
}
