package com.screening.util;

import com.screening.event.ResumeUploadedEvent;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

/**
 * Simulated AI Resume Analyzer.
 * 
 * Evaluates resumes using a multi-factor scoring algorithm:
 *   1. Skill Match Score — percentage of required skills found in the candidate's skills
 *   2. Experience Score — weighted score based on years of experience
 *   3. Keyword Score — density of technical keywords in the resume text
 * 
 * The overall score is a weighted average:
 *   Overall = (SkillMatch * 0.45) + (Experience * 0.25) + (Keyword * 0.30)
 */
@Component
public class AiResumeAnalyzer {

    /** Required skills to match against — configurable per job posting */
    private static final List<String> REQUIRED_SKILLS = Arrays.asList(
            "Java", "Spring Boot", "Kafka", "PostgreSQL", "REST API",
            "Microservices", "Docker", "Git", "SQL", "JPA"
    );

    /** Technical keywords to search for in resume text */
    private static final List<String> TECHNICAL_KEYWORDS = Arrays.asList(
            "microservices", "event-driven", "distributed", "scalable", "ci/cd",
            "agile", "rest api", "database", "cloud", "aws", "azure", "kubernetes",
            "docker", "testing", "unit test", "integration", "performance",
            "security", "authentication", "authorization", "caching", "redis",
            "elasticsearch", "monitoring", "logging", "design patterns",
            "solid", "clean code", "architecture", "api gateway", "load balancing"
    );

    /**
     * Calculates the skill match score (0-100).
     * Compares candidate skills against the configured required skills list.
     */
    public double calculateSkillMatchScore(String candidateSkills) {
        if (candidateSkills == null || candidateSkills.isBlank()) return 0.0;

        Set<String> candidateSkillSet = Arrays.stream(candidateSkills.split(","))
                .map(String::trim)
                .map(String::toLowerCase)
                .collect(Collectors.toSet());

        long matchCount = REQUIRED_SKILLS.stream()
                .map(String::toLowerCase)
                .filter(candidateSkillSet::contains)
                .count();

        return Math.min(100.0, (matchCount * 100.0) / REQUIRED_SKILLS.size());
    }

    /**
     * Calculates experience score (0-100).
     * Uses a tiered scoring system:
     *   0 years   → 10 (entry-level, some credit for applying)
     *   1-2 years → 30-50
     *   3-5 years → 60-80
     *   5-8 years → 80-90
     *   8+ years  → 90-100
     */
    public double calculateExperienceScore(Integer experienceYears) {
        if (experienceYears == null || experienceYears < 0) return 10.0;

        if (experienceYears == 0) return 10.0;
        if (experienceYears <= 2) return 30.0 + (experienceYears * 10.0);
        if (experienceYears <= 5) return 50.0 + ((experienceYears - 2) * 10.0);
        if (experienceYears <= 8) return 80.0 + ((experienceYears - 5) * 3.33);
        return Math.min(100.0, 90.0 + ((experienceYears - 8) * 2.0));
    }

    /**
     * Calculates keyword density score (0-100).
     * Scans the resume text for technical keywords and calculates
     * the percentage of keywords found.
     */
    public double calculateKeywordScore(String resumeText) {
        if (resumeText == null || resumeText.isBlank()) return 0.0;

        String lowerText = resumeText.toLowerCase();

        long keywordCount = TECHNICAL_KEYWORDS.stream()
                .filter(lowerText::contains)
                .count();

        return Math.min(100.0, (keywordCount * 100.0) / TECHNICAL_KEYWORDS.size());
    }

    /**
     * Calculates the overall composite score using weighted averaging.
     *   Skill Match:  45% weight
     *   Experience:   25% weight
     *   Keywords:     30% weight
     */
    public double calculateOverallScore(double skillMatch, double experience, double keyword) {
        return Math.round(((skillMatch * 0.45) + (experience * 0.25) + (keyword * 0.30)) * 100.0) / 100.0;
    }

    /**
     * Generates a hiring recommendation based on the overall score.
     */
    public String generateRecommendation(double overallScore) {
        if (overallScore >= 80) return "STRONG_YES";
        if (overallScore >= 60) return "YES";
        if (overallScore >= 40) return "MAYBE";
        return "NO";
    }

    /**
     * Extracts the most frequently mentioned skill from a comma-separated skills string.
     */
    public String extractTopSkill(String skills) {
        if (skills == null || skills.isBlank()) return "N/A";

        return Arrays.stream(skills.split(","))
                .map(String::trim)
                .filter(s -> !s.isEmpty())
                .findFirst()
                .orElse("N/A");
    }

    /**
     * Performs a full AI analysis on a resume event and returns all scores.
     */
    public Map<String, Object> analyzeResume(ResumeUploadedEvent event) {
        double skillMatchScore = calculateSkillMatchScore(event.getSkills());
        double experienceScore = calculateExperienceScore(event.getExperienceYears());
        double keywordScore = calculateKeywordScore(event.getResumeText());
        double overallScore = calculateOverallScore(skillMatchScore, experienceScore, keywordScore);
        String recommendation = generateRecommendation(overallScore);

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("skillMatchScore", skillMatchScore);
        result.put("experienceScore", experienceScore);
        result.put("keywordScore", keywordScore);
        result.put("overallScore", overallScore);
        result.put("recommendation", recommendation);

        return result;
    }
}
