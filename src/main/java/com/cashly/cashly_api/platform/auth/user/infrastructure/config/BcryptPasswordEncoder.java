package com.cashly.cashly_api.platform.auth.user.infrastructure.config;

import com.cashly.cashly_api.platform.auth.user.domain.services.PasswordEncoder;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class BcryptPasswordEncoder implements PasswordEncoder {

    private final BCryptPasswordEncoder bCryptPasswordEncoder;

    public BcryptPasswordEncoder(
            @Value("${cashly.security.bcrypt-strength:12}") int strength) {
        this.bCryptPasswordEncoder = new BCryptPasswordEncoder(strength);
    }

    @Override
    public String encode(String rawPassword) {
        if (rawPassword == null || rawPassword.isEmpty()) {
            throw new IllegalArgumentException(
                    "Raw password cannot be null or empty");
        }
        return bCryptPasswordEncoder.encode(rawPassword);
    }

    @Override
    public boolean matches(String rawPassword, String encodedPassword) {
        if (rawPassword == null || encodedPassword == null) {
            return false;
        }
        return bCryptPasswordEncoder.matches(rawPassword, encodedPassword);
    }
}
