package com.screening.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

/**
 * DTO for resume upload requests.
 * Contains validation annotations to ensure data integrity at the API layer.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ResumeUploadRequest {

    @NotBlank(message = "Candidate name is required")
    private String candidateName;

    @NotBlank(message = "Email is required")
    @Email(message = "Email must be valid")
    private String email;

    @NotBlank(message = "Job title is required")
    private String jobTitle;

    @NotBlank(message = "Skills are required (comma-separated)")
    private String skills;

    @Min(value = 0, message = "Experience years must be 0 or more")
    private Integer experienceYears;

    @NotBlank(message = "Resume text is required")
    private String resumeText;
}
