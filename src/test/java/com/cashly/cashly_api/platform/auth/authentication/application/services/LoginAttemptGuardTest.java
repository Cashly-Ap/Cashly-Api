package com.cashly.cashly_api.platform.auth.authentication.application.services;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.cashly.cashly_api.platform.auth.authentication.application.exceptions.TooManyLoginAttemptsException;
import com.cashly.cashly_api.platform.auth.authentication.application.ports.out.LoginAttemptStore;
import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class LoginAttemptGuardTest {

    private final InMemoryLoginAttemptStore store = new InMemoryLoginAttemptStore();
    private final LoginAttemptGuard guard = new LoginAttemptGuard(store, 5,
            Duration.ofMinutes(15));

    @Test
    void locks_an_account_after_the_configured_number_of_failures() {
        for (int attempt = 0; attempt < 5; attempt++) {
            guard.recordFailure("Admin@Cashly.test ");
        }

        assertThatThrownBy(() -> guard.checkAllowed("admin@cashly.test"))
                .isInstanceOf(TooManyLoginAttemptsException.class);
    }

    @Test
    void does_not_lock_below_the_threshold() {
        for (int attempt = 0; attempt < 4; attempt++) {
            guard.recordFailure("admin@cashly.test");
        }

        assertThatCode(() -> guard.checkAllowed("admin@cashly.test"))
                .doesNotThrowAnyException();
    }

    @Test
    void clears_failures_after_a_successful_login() {
        for (int attempt = 0; attempt < 4; attempt++) {
            guard.recordFailure("admin@cashly.test");
        }

        guard.recordSuccess("admin@cashly.test");

        assertThatCode(() -> guard.checkAllowed("admin@cashly.test"))
                .doesNotThrowAnyException();
        for (int attempt = 0; attempt < 4; attempt++) {
            guard.recordFailure("admin@cashly.test");
        }
        assertThatCode(() -> guard.checkAllowed("admin@cashly.test"))
                .doesNotThrowAnyException();
    }

    private static final class InMemoryLoginAttemptStore
            implements
                LoginAttemptStore {
        private final Map<String, Attempt> attempts = new HashMap<>();

        @Override
        public Optional<Attempt> find(String key) {
            return Optional.ofNullable(attempts.get(key));
        }

        @Override
        public void recordFailure(String key, Instant now, int maxAttempts,
                Duration lockDuration) {
            Attempt current = attempts.get(key);
            int failures = current == null ? 0 : current.failures();
            Instant lockedUntil = current == null ? null : current.lockedUntil();
            if (lockedUntil != null && lockedUntil.isAfter(now)) {
                return;
            }
            if (lockedUntil != null) {
                failures = 0;
                lockedUntil = null;
            }
            failures++;
            if (failures >= maxAttempts) {
                lockedUntil = now.plus(lockDuration);
            }
            attempts.put(key, new Attempt(failures, lockedUntil));
        }

        @Override
        public void clear(String key) {
            attempts.remove(key);
        }

        @Override
        public void deleteStale(Instant before) {
            attempts.clear();
        }
    }
}
