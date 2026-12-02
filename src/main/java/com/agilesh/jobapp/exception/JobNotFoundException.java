package com.agilesh.jobapp.exception;

// Thrown by JobService when a requested job ID does not exist
public class JobNotFoundException extends RuntimeException {

	public JobNotFoundException(int id) {
		super("Job not found: " + id);
	}
}
