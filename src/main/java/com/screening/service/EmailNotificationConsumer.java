package com.screening.service;

import com.screening.event.ResumeUploadedEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

/**
 * CONSUMER 2: Email Notification Service
 * 
 * Listens to the 'resume-events' Kafka topic and sends email notifications
 * when a new resume is uploaded. In production, this would integrate with
 * an SMTP server or email service (SendGrid, AWS SES, etc.).
 * 
 * For this demo, notifications are logged to the console.
 * 
 * Consumer Group: email-notification-group
 * 
 * Notifications sent:
 *   1. Acknowledgement email to the candidate
 *   2. Alert email to the hiring manager
 */
@Service
@Slf4j
public class EmailNotificationConsumer {

    @KafkaListener(
            topics = "${app.kafka.topic.resume-events}",
            groupId = "email-notification-group",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public void consumeAndNotify(ResumeUploadedEvent event) {
        log.info("📧 [Email Service] Received event for resume ID: {} | Candidate: {}",
                event.getResumeId(), event.getCandidateName());

        try {
            // Simulate sending candidate acknowledgement email
            sendCandidateAcknowledgement(event);

            // Simulate sending hiring manager alert
            sendHiringManagerAlert(event);

            log.info("📧 [Email Service] All notifications sent for resume ID: {}", event.getResumeId());

        } catch (Exception e) {
            log.error("❌ [Email Service] Failed to send notifications for resume ID: {}",
                    event.getResumeId(), e);
        }
    }

    /**
     * Simulates sending an acknowledgement email to the candidate.
     * In production: integrate with SMTP / SendGrid / AWS SES.
     */
    private void sendCandidateAcknowledgement(ResumeUploadedEvent event) {
        log.info("   ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
        log.info("   📬 CANDIDATE ACKNOWLEDGEMENT EMAIL");
        log.info("   ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
        log.info("   To:      {}", event.getEmail());
        log.info("   Subject: Thank you for applying - {} Position", event.getJobTitle());
        log.info("   Body:    Dear {},", event.getCandidateName());
        log.info("            Thank you for submitting your resume for the {} position.", event.getJobTitle());
        log.info("            We have received your application and our AI screening");
        log.info("            system is currently reviewing your qualifications.");
        log.info("            You will hear back from us within 3-5 business days.");
        log.info("   ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
    }

    /**
     * Simulates sending an alert email to the hiring manager.
     */
    private void sendHiringManagerAlert(ResumeUploadedEvent event) {
        log.info("   ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
        log.info("   📬 HIRING MANAGER ALERT");
        log.info("   ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
        log.info("   To:      hiring-manager@company.com");
        log.info("   Subject: New Resume Received - {} for {}", event.getCandidateName(), event.getJobTitle());
        log.info("   Body:    A new resume has been submitted:");
        log.info("            Candidate:  {}", event.getCandidateName());
        log.info("            Position:   {}", event.getJobTitle());
        log.info("            Experience: {} years", event.getExperienceYears());
        log.info("            Skills:     {}", event.getSkills());
        log.info("            AI scoring is in progress. Check the dashboard for results.");
        log.info("   ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━");
    }
}
