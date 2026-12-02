package com.agilesh.jobapp.model;

import java.util.List;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// Maps this class to the job_post database table
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "job_post")
public class JobPost {

	// Primary key generated automatically by MySQL
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer postId;

	private String postProfile;

	// Description is limited to 1000 characters in the database
	@Column(length = 1000)
	private String postDesc;

	private Integer reqExperience;

	// Simple string list stored in a separate collection table linked by post_id
	@ElementCollection
	@CollectionTable(name = "job_post_tech_stack", joinColumns = @JoinColumn(name = "post_id"))
	@Column(name = "tech")
	private List<String> postTechStack;
}
