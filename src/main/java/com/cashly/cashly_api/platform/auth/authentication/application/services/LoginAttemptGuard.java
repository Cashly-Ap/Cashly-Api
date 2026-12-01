package com.cashly.cashly_api.platform.auth.authentication.application.services;

import com.cashly.cashly_api.platform.auth.authentication.application.exceptions.TooManyLoginAttemptsException;
import com.cashly.cashly_api.platform.auth.authentication.application.ports.out.LoginAttemptStore;
import java.time.Duration;
import java.time.Instant;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class LoginAttemptGuard {

    private final LoginAttemptStore store;
    private final int maxAttempts;
    private final Duration lockDuration;

    public LoginAttemptGuard(LoginAttemptStore store,
            @Value("${cashly.auth.login.max-attempts:5}") int maxAttempts,
            @Value("${cashly.auth.login.lock-duration:PT15M}") Duration lockDuration) {
        this.store = store;
        this.maxAttempts = maxAttempts;
        this.lockDuration = lockDuration;
    }

    public void checkAllowed(String email) {
        Instant now = Instant.now();
        store.find(key(email)).ifPresent(attempt -> {
            if (attempt.lockedUntil() != null
                    && attempt.lockedUntil().isAfter(now)) {
                throw new TooManyLoginAttemptsException(
                        "Too many login attempts");
            }
        });
    }

    public void recordFailure(String email) {
        store.recordFailure(key(email), Instant.now(), maxAttempts,
                lockDuration);
    }

    public void recordSuccess(String email) {
        store.clear(key(email));
    }

    public void deleteStale(Instant before) {
        store.deleteStale(before);
    }

    private String key(String email) {
        return email == null || email.isBlank()
                ? "unknown"
                : email.trim().toLowerCase();
    }
}
