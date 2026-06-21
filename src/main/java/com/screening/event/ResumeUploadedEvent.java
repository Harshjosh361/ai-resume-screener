package com.screening.event;

import lombok.*;
import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Kafka event payload published when a resume is uploaded.
 * This event is consumed by three independent consumer services:
 *   1. AI Scoring Service
 *   2. Email Notification Service
 *   3. Analytics Service
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ResumeUploadedEvent implements Serializable {

    private Long resumeId;
    private String candidateName;
    private String email;
    private String jobTitle;
    private String skills;
    private Integer experienceYears;
    private String resumeText;
    private LocalDateTime uploadedAt;
}
