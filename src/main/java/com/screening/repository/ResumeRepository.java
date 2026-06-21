package com.screening.repository;

import com.screening.model.Resume;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ResumeRepository extends JpaRepository<Resume, Long> {

    List<Resume> findByStatus(String status);

    List<Resume> findByJobTitleContainingIgnoreCase(String jobTitle);
}
