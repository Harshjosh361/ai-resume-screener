package com.screening.service;

import com.screening.event.ResumeUploadedEvent;
import com.screening.model.RecruitmentMetrics;
import com.screening.repository.RecruitmentMetricsRepository;
import com.screening.repository.ResumeScoreRepository;
import com.screening.util.AiResumeAnalyzer;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class AnalyticsConsumer {

    private final RecruitmentMetricsRepository metricsRepository;
    private final ResumeScoreRepository resumeScoreRepository;
    private final AiResumeAnalyzer aiResumeAnalyzer;

    @KafkaListener(
            topics = "${app.kafka.topic.resume-events}",
            groupId = "analytics-group",
            containerFactory = "kafkaListenerContainerFactory"
    )
    @Transactional
    public void consumeAndUpdateMetrics(ResumeUploadedEvent event) {
        log.info("[Analytics] Received event for resume ID: {}", event.getResumeId());

        try {
            RecruitmentMetrics metrics = metricsRepository.findAll().stream()
                    .findFirst()
                    .orElse(RecruitmentMetrics.builder()
                            .totalResumesProcessed(0L)
                            .avgScore(0.0)
                            .topSkill("N/A")
                            .resumesToday(0L)
                            .lastUpdated(LocalDateTime.now())
                            .build());

            metrics.setTotalResumesProcessed(metrics.getTotalResumesProcessed() + 1);
            metrics.setResumesToday(metrics.getResumesToday() + 1);

            Double avgScore = resumeScoreRepository.findAverageOverallScore();
            if (avgScore != null) {
                metrics.setAvgScore(Math.round(avgScore * 100.0) / 100.0);
            }

            metrics.setTopSkill(aiResumeAnalyzer.extractTopSkill(event.getSkills()));
            metrics.setLastUpdated(LocalDateTime.now());
            metricsRepository.save(metrics);

            log.info("[Analytics] Metrics updated | Total: {} | Avg: {} | Top Skill: {}",
                    metrics.getTotalResumesProcessed(), metrics.getAvgScore(), metrics.getTopSkill());

        } catch (Exception e) {
            log.error("[Analytics] Failed for resume ID: {}", event.getResumeId(), e);
        }
    }
}
