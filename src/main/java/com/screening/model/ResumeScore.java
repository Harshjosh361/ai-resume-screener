package com.screening.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

/**
 * JPA Entity representing the AI-generated score for a resume.
 * Created by the AI Scoring Consumer after processing a ResumeUploadedEvent.
 */
@Entity
@Table(name = "resume_scores")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ResumeScore {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "resume_id", nullable = false, unique = true)
    @JsonIgnore
    private Resume resume;

    /** Overall composite score (0-100) */
    private Double overallScore;

    /** How well candidate skills match the job requirements (0-100) */
    private Double skillMatchScore;

    /** Score based on years of experience (0-100) */
    private Double experienceScore;

    /** Score based on keyword density in resume text (0-100) */
    private Double keywordScore;

    /** AI recommendation: STRONG_YES, YES, MAYBE, NO */
    @Column(nullable = false)
    private String recommendation;

    @Column(nullable = false, updatable = false)
    @Builder.Default
    private LocalDateTime scoredAt = LocalDateTime.now();
}
