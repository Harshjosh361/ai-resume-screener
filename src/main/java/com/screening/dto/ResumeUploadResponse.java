package com.screening.dto;

import lombok.*;
import java.time.LocalDateTime;

/**
 * DTO for resume upload response.
 * Returned after a resume is successfully uploaded and published to Kafka.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ResumeUploadResponse {

    private Long resumeId;
    private String candidateName;
    private String status;
    private String message;
    private LocalDateTime uploadedAt;
}
