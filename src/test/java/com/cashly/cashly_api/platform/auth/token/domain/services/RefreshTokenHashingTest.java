package com.cashly.cashly_api.platform.auth.token.domain.services;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

class RefreshTokenHashingTest {

    @Test
    void produces_a_stable_64_character_hex_digest() {
        String hash = RefreshTokenHashing.hash("seed-refresh-admin");

        assertThat(hash).hasSize(64).matches("[0-9a-f]{64}");
        assertThat(RefreshTokenHashing.hash("seed-refresh-admin"))
                .isEqualTo(hash);
    }

    @Test
    void detects_already_hashed_values() {
        assertThat(RefreshTokenHashing.isHash(
                RefreshTokenHashing.hash("token"))).isTrue();
        assertThat(RefreshTokenHashing.isHash("raw-token")).isFalse();
        assertThat(RefreshTokenHashing.isHash(null)).isFalse();
    }

    @Test
    void rejects_null_tokens() {
        assertThatThrownBy(() -> RefreshTokenHashing.hash(null))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
