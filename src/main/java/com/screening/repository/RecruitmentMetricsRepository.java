package com.screening.repository;

import com.screening.model.RecruitmentMetrics;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RecruitmentMetricsRepository extends JpaRepository<RecruitmentMetrics, Long> {
}
