package com.gossamercms.contact.services;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ContactSubmissionSpamGuardTest {

    @Test
    void dropsFilledHoneypot() {
        assertTrue(ContactSubmissionSpamGuard.isHoneypotFilled(Map.of("company_website", "https://spam.example")));
        assertFalse(ContactSubmissionSpamGuard.isHoneypotFilled(Map.of("company_website", "")));
        assertFalse(ContactSubmissionSpamGuard.isHoneypotFilled(Map.of("fullName", "Ada")));
    }

    @Test
    void rejectsSubmissionsUnderThreeSeconds() {
        Instant now = Instant.parse("2026-12-22T19:00:03Z");
        assertTrue(ContactSubmissionSpamGuard.isTooFast(
                Map.of("drawnAt", "2026-12-22T19:00:01Z"), now));
        assertFalse(ContactSubmissionSpamGuard.isTooFast(
                Map.of("drawnAt", "2026-12-22T19:00:00Z"), now));
        assertTrue(ContactSubmissionSpamGuard.isTooFast(Map.of(), now));
    }
}
