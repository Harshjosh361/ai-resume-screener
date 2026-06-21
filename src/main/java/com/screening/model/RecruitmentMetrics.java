package com.screening.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

/**
 * JPA Entity tracking aggregate recruitment metrics.
 * Updated by the Analytics Consumer after each resume processing event.
 */
@Entity
@Table(name = "recruitment_metrics")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RecruitmentMetrics {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Builder.Default
    private Long totalResumesProcessed = 0L;

    @Builder.Default
    private Double avgScore = 0.0;

    private String topSkill;

    @Builder.Default
    private Long resumesToday = 0L;

    @Column(nullable = false)
    @Builder.Default
    private LocalDateTime lastUpdated = LocalDateTime.now();
}
