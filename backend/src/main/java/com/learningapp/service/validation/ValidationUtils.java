package com.learningapp.service.validation;

import org.springframework.util.StringUtils;

import java.util.Objects;

/**
 * The validation rules that the services share.
 *
 * <p>These checks used to live inline in the service methods, mixed in with the business rules.
 * They are collected here so the services only describe what the request has to contain, and the
 * wording of the resulting error message sits in one place.
 *
 * <p>Every helper throws {@link IllegalArgumentException}, which the global exception handler
 * turns into a {@code 400 Bad Request} carrying the supplied message. The messages are the ones
 * the services produced before, so the responses they generate are unchanged.
 */
public final class ValidationUtils {

    private ValidationUtils() {
    }

    /**
     * Returns the trimmed value, or the supplied fallback when the value is null or blank.
     *
     * <p>Trimming happens before the value is used, so a value that only differs by surrounding
     * whitespace is treated as the same value everywhere.
     */
    public static String trimToDefault(String value, String fallback) {
        if (value == null) {
            return fallback;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? fallback : trimmed;
    }

    /**
     * Throws when the value is null.
     *
     * @param value   the value to check
     * @param message the message to report when the value is missing
     */
    public static void requireNonNull(Object value, String message) {
        if (value == null) {
            throw new IllegalArgumentException(message);
        }
    }

    /**
     * Throws when the value is null or contains only whitespace.
     *
     * @param value   the value to check
     * @param message the message to report when the value is missing
     */
    public static void requireNonBlank(String value, String message) {
        if (!StringUtils.hasText(value)) {
            throw new IllegalArgumentException(message);
        }
    }

    /**
     * Throws when a value and its confirmation do not match.
     *
     * <p>A missing value counts as a mismatch, so a request that omits one of the two is
     * reported as a mismatch rather than as a server error.
     */
    public static void requireMatchingPasswords(String password, String confirmPassword) {
        if (!Objects.equals(password, confirmPassword)) {
            throw new IllegalArgumentException("Passwords do not match.");
        }
    }
}
