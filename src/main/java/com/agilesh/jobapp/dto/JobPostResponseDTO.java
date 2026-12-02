package com.agilesh.jobapp.dto;

import java.util.List;

import com.agilesh.jobapp.entity.JobPost;

public record JobPostResponseDTO(
        Integer postId,
        String postProfile,
        String postDesc,
        Integer reqExperience,
        List<String> postTechStack) {

    // Entity -> response. Call it inside a transaction so the tech stack list can load.
    public static JobPostResponseDTO from(JobPost job) {
        return new JobPostResponseDTO(
                job.getPostId(),
                job.getPostProfile(),
                job.getPostDesc(),
                job.getReqExperience(),
                List.copyOf(job.getPostTechStack()));
    }
}
