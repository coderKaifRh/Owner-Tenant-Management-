package com.tak.web.service;

import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * In-memory brute-force protection and login attempt throttling service.
 * Temporarily locks out an identifier (username or IP) after MAX_ATTEMPTS consecutive failures.
 */
@Service
public class LoginAttemptService {

    public static final int MAX_ATTEMPTS = 5;
    private static final long LOCK_DURATION_SECONDS = 15 * 60; // 15 minutes

    private static class AttemptRecord {
        int attempts;
        Instant lockUntil;
    }

    private final Map<String, AttemptRecord> attemptCache = new ConcurrentHashMap<>();

    public void loginSucceeded(String key) {
        if (key != null) {
            attemptCache.remove(key.toLowerCase());
        }
    }

    public void loginFailed(String key) {
        if (key == null || key.isBlank()) {
            return;
        }
        String normalizedKey = key.toLowerCase();
        attemptCache.compute(normalizedKey, (k, record) -> {
            if (record == null) {
                record = new AttemptRecord();
            }
            if (record.lockUntil != null && Instant.now().isAfter(record.lockUntil)) {
                record.attempts = 0;
                record.lockUntil = null;
            }
            record.attempts++;
            if (record.attempts >= MAX_ATTEMPTS) {
                record.lockUntil = Instant.now().plusSeconds(LOCK_DURATION_SECONDS);
            }
            return record;
        });
    }

    public boolean isBlocked(String key) {
        if (key == null || key.isBlank()) {
            return false;
        }
        AttemptRecord record = attemptCache.get(key.toLowerCase());
        if (record == null || record.lockUntil == null) {
            return false;
        }
        if (Instant.now().isAfter(record.lockUntil)) {
            attemptCache.remove(key.toLowerCase());
            return false;
        }
        return true;
    }
}
