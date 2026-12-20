package com.tak.web.service;

import org.springframework.stereotype.Component;

import java.util.Locale;
import java.util.Set;

/**
 * Centralized password strength and placeholder validation policy shared across
 * SuperAdmin bootstrap, customer registration, and password rotation flows.
 */
@Component
public class PasswordPolicy {

    public static final String PLACEHOLDER_PREFIX = "__REPLACE";
    public static final int MIN_REGISTRATION_LENGTH = 6;
    public static final int MIN_ROTATION_LENGTH = 8;
    public static final int MIN_PRODUCTION_PASSWORD_LENGTH = 12;

    private static final Set<String> COMMON_PASSWORDS = Set.of(
            "passwordpassword", "administrator", "admin12345678", "welcome123456"
    );

    public boolean isPlaceholder(String password) {
        return password == null || password.isBlank() || password.startsWith(PLACEHOLDER_PREFIX);
    }

    public void validateProdAdminPassword(String password, String username) {
        String normalizedPassword = password == null ? "" : password.toLowerCase(Locale.ROOT);
        boolean containsUpper = password != null && password.chars().anyMatch(Character::isUpperCase);
        boolean containsLower = password != null && password.chars().anyMatch(Character::isLowerCase);
        boolean containsDigit = password != null && password.chars().anyMatch(Character::isDigit);
        boolean containsSymbol = password != null && password.chars().anyMatch(ch -> !Character.isLetterOrDigit(ch));
        int characterGroups = (containsUpper ? 1 : 0) + (containsLower ? 1 : 0)
                + (containsDigit ? 1 : 0) + (containsSymbol ? 1 : 0);
        String normalizedUsername = username == null ? "" : username.trim().toLowerCase(Locale.ROOT);

        boolean weakPassword = password == null || password.isBlank()
                || password.length() < MIN_PRODUCTION_PASSWORD_LENGTH
                || password.startsWith(PLACEHOLDER_PREFIX)
                || normalizedPassword.contains("change_me")
                || normalizedPassword.contains("password")
                || (!normalizedUsername.isEmpty() && normalizedPassword.contains(normalizedUsername))
                || COMMON_PASSWORDS.contains(normalizedPassword)
                || characterGroups < 3;

        if (weakPassword) {
            throw new IllegalStateException(
                    "STARTUP ABORTED: DEFAULT_ADMIN_PASSWORD must be at least 12 characters, include at least three character types, and not be a common value, placeholder, or the admin username when running in 'prod' profile."
            );
        }
    }

    public void validateRegistrationPassword(String rawPassword) {
        if (rawPassword == null || rawPassword.length() < MIN_REGISTRATION_LENGTH) {
            throw new IllegalArgumentException("Password must be at least 6 characters long.");
        }
    }

    public void validateRotationPassword(String newPassword) {
        if (newPassword == null || newPassword.length() < MIN_ROTATION_LENGTH) {
            throw new IllegalArgumentException("New password must be at least 8 characters long.");
        }
        String normalized = newPassword.toLowerCase(Locale.ROOT);
        if ("admin".equals(normalized) || normalized.contains("change_me") || newPassword.startsWith(PLACEHOLDER_PREFIX)) {
            throw new IllegalArgumentException("New password cannot use a weak or placeholder value.");
        }
    }
}
