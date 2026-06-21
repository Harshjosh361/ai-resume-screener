package com.screening.repository;

import com.screening.model.ResumeScore;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ResumeScoreRepository extends JpaRepository<ResumeScore, Long> {

    Optional<ResumeScore> findByResumeId(Long resumeId);

    @Query("SELECT AVG(rs.overallScore) FROM ResumeScore rs")
    Double findAverageOverallScore();
}
