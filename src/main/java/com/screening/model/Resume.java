package com.screening.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

/**
 * JPA Entity representing an uploaded resume.
 */
@Entity
@Table(name = "resumes")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Resume {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String candidateName;

    @Column(nullable = false)
    private String email;

    private String jobTitle;

    @Column(columnDefinition = "TEXT")
    private String skills;

    private Integer experienceYears;

    @Column(columnDefinition = "TEXT")
    private String resumeText;

    @Column(nullable = false)
    @Builder.Default
    private String status = "UPLOADED";

    @Column(nullable = false, updatable = false)
    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();

    @OneToOne(mappedBy = "resume", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private ResumeScore score;
}
