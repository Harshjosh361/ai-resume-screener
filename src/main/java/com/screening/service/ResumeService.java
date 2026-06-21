package com.screening.service;

import com.screening.dto.ResumeUploadRequest;
import com.screening.dto.ResumeUploadResponse;
import com.screening.event.ResumeUploadedEvent;
import com.screening.model.Resume;
import com.screening.model.ResumeScore;
import com.screening.model.RecruitmentMetrics;
import com.screening.repository.ResumeRepository;
import com.screening.repository.ResumeScoreRepository;
import com.screening.repository.RecruitmentMetricsRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.SendResult;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * Core Resume Service.
 * 
 * Handles resume upload operations:
 *   1. Validates and persists the resume to PostgreSQL
 *   2. Publishes a ResumeUploadedEvent to the Kafka 'resume-events' topic
 *   3. Provides query methods for resumes, scores, and analytics
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class ResumeService {

    private final ResumeRepository resumeRepository;
    private final ResumeScoreRepository resumeScoreRepository;
    private final RecruitmentMetricsRepository metricsRepository;
    private final KafkaTemplate<String, ResumeUploadedEvent> kafkaTemplate;

    @Value("${app.kafka.topic.resume-events}")
    private String resumeEventsTopic;

    /**
     * Uploads a resume: saves to DB and publishes Kafka event.
     */
    public ResumeUploadResponse uploadResume(ResumeUploadRequest request) {
        // 1. Save resume to PostgreSQL
        Resume resume = Resume.builder()
                .candidateName(request.getCandidateName())
                .email(request.getEmail())
                .jobTitle(request.getJobTitle())
                .skills(request.getSkills())
                .experienceYears(request.getExperienceYears())
                .resumeText(request.getResumeText())
                .status("UPLOADED")
                .createdAt(LocalDateTime.now())
                .build();

        Resume savedResume = resumeRepository.save(resume);
        log.info("✅ Resume saved to database with ID: {}", savedResume.getId());

        // 2. Build Kafka event
        ResumeUploadedEvent event = ResumeUploadedEvent.builder()
                .resumeId(savedResume.getId())
                .candidateName(savedResume.getCandidateName())
                .email(savedResume.getEmail())
                .jobTitle(savedResume.getJobTitle())
                .skills(savedResume.getSkills())
                .experienceYears(savedResume.getExperienceYears())
                .resumeText(savedResume.getResumeText())
                .uploadedAt(savedResume.getCreatedAt())
                .build();

        // 3. Publish to Kafka (async with callback logging)
        CompletableFuture<SendResult<String, ResumeUploadedEvent>> future =
                kafkaTemplate.send(resumeEventsTopic, String.valueOf(savedResume.getId()), event);

        future.whenComplete((result, ex) -> {
            if (ex != null) {
                log.error("❌ Failed to publish ResumeUploadedEvent for ID: {}", savedResume.getId(), ex);
            } else {
                log.info("📤 ResumeUploadedEvent published to topic '{}' | partition: {} | offset: {}",
                        resumeEventsTopic,
                        result.getRecordMetadata().partition(),
                        result.getRecordMetadata().offset());
            }
        });

        // 4. Build response
        return ResumeUploadResponse.builder()
                .resumeId(savedResume.getId())
                .candidateName(savedResume.getCandidateName())
                .status("UPLOADED")
                .message("Resume uploaded successfully. AI scoring, email notification, and analytics processing initiated.")
                .uploadedAt(savedResume.getCreatedAt())
                .build();
    }

    /**
     * Returns all uploaded resumes.
     */
    public List<Resume> getAllResumes() {
        return resumeRepository.findAll();
    }

    /**
     * Returns a specific resume by ID.
     */
    public Resume getResumeById(Long id) {
        return resumeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Resume not found with ID: " + id));
    }

    /**
     * Returns the AI score for a specific resume.
     */
    public ResumeScore getScoreByResumeId(Long resumeId) {
        return resumeScoreRepository.findByResumeId(resumeId)
                .orElseThrow(() -> new RuntimeException("Score not yet available for resume ID: " + resumeId));
    }

    /**
     * Returns recruitment analytics/metrics.
     */
    public RecruitmentMetrics getAnalytics() {
        return metricsRepository.findAll().stream()
                .findFirst()
                .orElse(RecruitmentMetrics.builder()
                        .totalResumesProcessed(0L)
                        .avgScore(0.0)
                        .topSkill("N/A")
                        .resumesToday(0L)
                        .lastUpdated(LocalDateTime.now())
                        .build());
    }
}
