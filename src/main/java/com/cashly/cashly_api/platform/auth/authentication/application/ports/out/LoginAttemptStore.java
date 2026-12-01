package com.cashly.cashly_api.platform.auth.authentication.application.ports.out;

import java.time.Duration;
import java.time.Instant;
import java.util.Optional;

public interface LoginAttemptStore {

    Optional<Attempt> find(String key);

    void recordFailure(String key, Instant now, int maxAttempts,
            Duration lockDuration);

    void clear(String key);

    void deleteStale(Instant before);

    record Attempt(int failures, Instant lockedUntil) {
    }
}
