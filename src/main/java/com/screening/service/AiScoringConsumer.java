package com.screening.service;

import com.screening.event.ResumeUploadedEvent;
import com.screening.model.Resume;
import com.screening.model.ResumeScore;
import com.screening.repository.ResumeRepository;
import com.screening.repository.ResumeScoreRepository;
import com.screening.util.AiResumeAnalyzer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * CONSUMER 1: AI Scoring Service
 * 
 * Listens to the 'resume-events' Kafka topic and performs AI-based
 * scoring on each uploaded resume. Results are persisted to the
 * resume_scores table in PostgreSQL.
 * 
 * Consumer Group: ai-scoring-group
 * 
 * Scoring Algorithm:
 *   - Skill Match Score (45% weight): Compares candidate skills vs required skills
 *   - Experience Score (25% weight): Tiered scoring based on years of experience
 *   - Keyword Score (30% weight): Technical keyword density in resume text
 *   - Overall Score: Weighted average of all three factors
 *   - Recommendation: STRONG_YES / YES / MAYBE / NO based on overall score
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AiScoringConsumer {

    private final ResumeScoreRepository resumeScoreRepository;
    private final ResumeRepository resumeRepository;
    private final AiResumeAnalyzer aiResumeAnalyzer;

    @KafkaListener(
            topics = "${app.kafka.topic.resume-events}",
            groupId = "ai-scoring-group",
            containerFactory = "kafkaListenerContainerFactory"
    )
    @Transactional
    public void consumeAndScore(ResumeUploadedEvent event) {
        log.info("🤖 [AI Scoring] Received event for resume ID: {} | Candidate: {}",
                event.getResumeId(), event.getCandidateName());

        try {
            // Perform AI analysis
            Map<String, Object> analysis = aiResumeAnalyzer.analyzeResume(event);

            double skillMatchScore = (double) analysis.get("skillMatchScore");
            double experienceScore = (double) analysis.get("experienceScore");
            double keywordScore = (double) analysis.get("keywordScore");
            double overallScore = (double) analysis.get("overallScore");
            String recommendation = (String) analysis.get("recommendation");

            // Fetch the resume entity for the relationship
            Resume resume = resumeRepository.findById(event.getResumeId())
                    .orElseThrow(() -> new RuntimeException("Resume not found: " + event.getResumeId()));

            // Save score to database
            ResumeScore score = ResumeScore.builder()
                    .resume(resume)
                    .skillMatchScore(skillMatchScore)
                    .experienceScore(experienceScore)
                    .keywordScore(keywordScore)
                    .overallScore(overallScore)
                    .recommendation(recommendation)
                    .scoredAt(LocalDateTime.now())
                    .build();

            resumeScoreRepository.save(score);

            // Update resume status
            resume.setStatus("SCORED");
            resumeRepository.save(resume);

            log.info("🤖 [AI Scoring] Resume ID: {} scored successfully", event.getResumeId());
            log.info("   Skill Match: {} | Experience: {} | Keywords: {}",
                    skillMatchScore, experienceScore, keywordScore);
            log.info("   Overall Score: {} | Recommendation: {}", overallScore, recommendation);

        } catch (Exception e) {
            log.error("❌ [AI Scoring] Failed to process resume ID: {}", event.getResumeId(), e);
        }
    }
}
