package com.castcall.service;

import com.castcall.model.Audition;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Email notifications. For the demo these are written to the log, so no mail server is needed.
 * To send real emails, add spring-boot-starter-mail and call JavaMailSender in these two methods.
 */
@Service
public class NotificationService {

    private static final Logger log = LoggerFactory.getLogger(NotificationService.class);

    public void auditionSubmitted(Audition audition) {
        log.info("[EMAIL] To: {} | Subject: Submission received for '{}'",
                audition.getActor().getEmail(), audition.getCastingCall().getTitle());
        log.info("[EMAIL] To: {} | Subject: New submission from {} (skill match {}%)",
                audition.getCastingCall().getCreatedBy().getEmail(),
                audition.getActor().getName(), audition.getMatchScore());
    }

    public void statusChanged(Audition audition) {
        log.info("[EMAIL] To: {} | Subject: Your submission for '{}' is now {}",
                audition.getActor().getEmail(), audition.getCastingCall().getTitle(), audition.getStatus());
    }
}
