package com.gossamercms.contact.services;

import java.time.Duration;
import java.time.Instant;
import java.time.format.DateTimeParseException;
import java.util.Map;

public final class ContactSubmissionSpamGuard {

    public static final String HONEYPOT_FIELD = "company_website";
    public static final String DRAWN_AT_FIELD = "drawnAt";
    public static final Duration MIN_FILL_TIME = Duration.ofSeconds(3);

    private ContactSubmissionSpamGuard() {
    }

    public static boolean isHoneypotFilled(Map<String, Object> values) {
        if (values == null) {
            return false;
        }
        Object raw = values.get(HONEYPOT_FIELD);
        if (raw == null) {
            return false;
        }
        return !raw.toString().isBlank();
    }

    public static boolean isTooFast(Map<String, Object> values, Instant now) {
        Instant drawnAt = parseDrawnAt(values == null ? null : values.get(DRAWN_AT_FIELD));
        if (drawnAt == null || now == null) {
            return true;
        }
        return Duration.between(drawnAt, now).compareTo(MIN_FILL_TIME) < 0;
    }

    static Instant parseDrawnAt(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof Instant instant) {
            return instant;
        }
        if (value instanceof Number number) {
            return Instant.ofEpochMilli(number.longValue());
        }
        if (value instanceof String text) {
            String trimmed = text.trim();
            if (trimmed.isEmpty()) {
                return null;
            }
            try {
                return Instant.parse(trimmed);
            } catch (DateTimeParseException ignored) {
                try {
                    return Instant.ofEpochMilli(Long.parseLong(trimmed));
                } catch (NumberFormatException ignoredNumber) {
                    return null;
                }
            }
        }
        return null;
    }
}
