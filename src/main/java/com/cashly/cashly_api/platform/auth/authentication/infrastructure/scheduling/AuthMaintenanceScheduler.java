package com.cashly.cashly_api.platform.auth.authentication.infrastructure.scheduling;

import com.cashly.cashly_api.platform.auth.authentication.application.services.LoginAttemptGuard;
import com.cashly.cashly_api.platform.auth.token.domain.repository.RefreshTokenRepository;
import java.time.Duration;
import java.time.Instant;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class AuthMaintenanceScheduler {

    private static final Duration LOGIN_ATTEMPT_RETENTION = Duration.ofDays(1);

    private final RefreshTokenRepository refreshTokens;
    private final LoginAttemptGuard loginAttempts;

    public AuthMaintenanceScheduler(RefreshTokenRepository refreshTokens,
            LoginAttemptGuard loginAttempts) {
        this.refreshTokens = refreshTokens;
        this.loginAttempts = loginAttempts;
    }

    @Scheduled(cron = "${cashly.auth.maintenance-cron:0 0 3 * * *}")
    public void cleanup() {
        refreshTokens.deleteExpiredTokens();
        loginAttempts.deleteStale(Instant.now().minus(LOGIN_ATTEMPT_RETENTION));
    }
}
