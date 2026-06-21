package com.screening.controller;

import com.screening.dto.ResumeUploadRequest;
import com.screening.dto.ResumeUploadResponse;
import com.screening.model.RecruitmentMetrics;
import com.screening.model.Resume;
import com.screening.model.ResumeScore;
import com.screening.service.PdfParserService;
import com.screening.service.ResumeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * REST Controller for the AI Resume Screening System.
 * Provides endpoints for resume upload (JSON + PDF), retrieval, scoring, and analytics.
 */
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class ResumeController {

    private final ResumeService resumeService;
    private final PdfParserService pdfParserService;

    /**
     * POST /api/resumes — Upload a new resume via JSON.
     */
    @PostMapping("/resumes")
    public ResponseEntity<ResumeUploadResponse> uploadResume(
            @Valid @RequestBody ResumeUploadRequest request) {
        log.info("Received JSON resume upload for: {}", request.getCandidateName());
        return ResponseEntity.status(HttpStatus.CREATED).body(resumeService.uploadResume(request));
    }

    /**
     * POST /api/resumes/upload — Upload a real PDF resume file.
     * Accepts multipart/form-data with the PDF and candidate metadata fields.
     */
    @PostMapping(value = "/resumes/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ResumeUploadResponse> uploadPdfResume(
            @RequestParam("file") MultipartFile file,
            @RequestParam("candidateName") String candidateName,
            @RequestParam("email") String email,
            @RequestParam("jobTitle") String jobTitle,
            @RequestParam("skills") String skills,
            @RequestParam("experienceYears") Integer experienceYears) {

        if (file.isEmpty()) {
            throw new RuntimeException("Please select a PDF file to upload.");
        }
        if (!file.getContentType().equals("application/pdf")) {
            throw new RuntimeException("Only PDF files are supported. Received: " + file.getContentType());
        }

        log.info("Received PDF upload from: {} | file: {}", candidateName, file.getOriginalFilename());

        try {
            String extractedText = pdfParserService.extractText(file);
            ResumeUploadRequest request = ResumeUploadRequest.builder()
                    .candidateName(candidateName)
                    .email(email)
                    .jobTitle(jobTitle)
                    .skills(skills)
                    .experienceYears(experienceYears)
                    .resumeText(extractedText)
                    .build();

            return ResponseEntity.status(HttpStatus.CREATED).body(resumeService.uploadResume(request));

        } catch (Exception e) {
            log.error("PDF parsing failed: {}", e.getMessage(), e);
            throw new RuntimeException("Failed to process PDF: " + e.getMessage());
        }
    }

    /**
     * GET /api/resumes — List all uploaded resumes.
     */
    @GetMapping("/resumes")
    public ResponseEntity<List<Resume>> getAllResumes() {
        return ResponseEntity.ok(resumeService.getAllResumes());
    }

    /**
     * GET /api/resumes/{id} — Get a specific resume by ID.
     */
    @GetMapping("/resumes/{id}")
    public ResponseEntity<Resume> getResumeById(@PathVariable Long id) {
        return ResponseEntity.ok(resumeService.getResumeById(id));
    }

    /**
     * GET /api/resumes/{id}/score — Get the AI score for a resume.
     */
    @GetMapping("/resumes/{id}/score")
    public ResponseEntity<ResumeScore> getResumeScore(@PathVariable Long id) {
        return ResponseEntity.ok(resumeService.getScoreByResumeId(id));
    }

    /**
     * GET /api/analytics — Get recruitment metrics/analytics.
     */
    @GetMapping("/analytics")
    public ResponseEntity<RecruitmentMetrics> getAnalytics() {
        return ResponseEntity.ok(resumeService.getAnalytics());
    }

    /**
     * GET /api/health — Simple health check endpoint.
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> healthCheck() {
        Map<String, Object> status = new HashMap<>();
        status.put("status", "UP");
        status.put("service", "AI Resume Screener");
        status.put("timestamp", java.time.LocalDateTime.now().toString());
        return ResponseEntity.ok(status);
    }
}
