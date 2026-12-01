package com.cashly.cashly_api.platform.auth.authentication.infrastructure.persistence.adapters;

import com.cashly.cashly_api.platform.auth.authentication.application.ports.out.LoginAttemptStore;
import java.sql.Timestamp;
import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class JdbcLoginAttemptStore implements LoginAttemptStore {

    private final JdbcTemplate jdbc;

    public JdbcLoginAttemptStore(JdbcTemplate jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public Optional<Attempt> find(String key) {
        return jdbc.query(
                "select failures, locked_until from auth_login_attempts where attempt_key=?",
                (rs, row) -> new Attempt(rs.getInt("failures"),
                        instant(rs.getTimestamp("locked_until"))),
                key).stream().findFirst();
    }

    @Override
    public void recordFailure(String key, Instant now, int maxAttempts,
            Duration lockDuration) {
        jdbc.update(
                "insert ignore into auth_login_attempts(attempt_key, failures, locked_until, updated_at) values(?,0,null,?)",
                key, Timestamp.from(now));
        Attempt current = jdbc.queryForObject(
                "select failures, locked_until from auth_login_attempts where attempt_key=? for update",
                (rs, row) -> new Attempt(rs.getInt("failures"),
                        instant(rs.getTimestamp("locked_until"))),
                key);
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

        jdbc.update(
                "update auth_login_attempts set failures=?, locked_until=?, updated_at=? where attempt_key=?",
                failures,
                lockedUntil == null ? null : Timestamp.from(lockedUntil),
                Timestamp.from(now), key);
    }

    @Override
    public void clear(String key) {
        jdbc.update("delete from auth_login_attempts where attempt_key=?", key);
    }

    @Override
    public void deleteStale(Instant before) {
        jdbc.update(
                "delete from auth_login_attempts where updated_at < ?",
                Timestamp.from(before));
    }

    private static Instant instant(Timestamp value) {
        return value == null ? null : value.toInstant();
    }
}
