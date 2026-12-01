package com.cashly.cashly_api.platform.auth.authentication.application.login.use_case;

import com.cashly.cashly_api.platform.auth.authentication.application.dto.response.AuthenticatedEntityResponse;
import com.cashly.cashly_api.platform.auth.authentication.application.dto.response.AuthenticationResponse;
import com.cashly.cashly_api.platform.auth.authentication.application.login.request.LoginRequest;
import com.cashly.cashly_api.platform.auth.authentication.domain.entity.Authenticable;
import com.cashly.cashly_api.platform.auth.authentication.domain.services.AuthenticableResolver;
import com.cashly.cashly_api.platform.auth.user.domain.services.PasswordEncoder;
import com.cashly.cashly_api.platform.auth.token.domain.repository.RefreshTokenRepository;
import com.cashly.cashly_api.platform.auth.token.domain.services.TokenService;
import com.cashly.cashly_api.platform.auth.token.domain.entity.RefreshToken;
import com.cashly.cashly_api.platform.auth.authentication.application.exceptions.InvalidCredentialsException;
import org.springframework.transaction.annotation.Transactional;

import com.cashly.cashly_api.platform.auth.mfa.application.services.MfaService;
import com.cashly.cashly_api.platform.auth.authentication.application.services.LoginAttemptGuard;
public class LoginUserUseCase {

    private final com.cashly.cashly_api.platform.auth.mfa.application.services.MfaService mfa;

    private final AuthenticableResolver authenticableResolver;
    private final RefreshTokenRepository refreshTokenRepository;
    private final TokenService tokenService;
    private final PasswordEncoder passwordEncoder;
    private final LoginAttemptGuard loginAttempts;

    public LoginUserUseCase(AuthenticableResolver authenticableResolver,
            RefreshTokenRepository refreshTokenRepository,
            TokenService tokenService, PasswordEncoder passwordEncoder,
            com.cashly.cashly_api.platform.auth.mfa.application.services.MfaService mfa,
            LoginAttemptGuard loginAttempts) {
        this.mfa = mfa;
        this.authenticableResolver = authenticableResolver;
        this.refreshTokenRepository = refreshTokenRepository;
        this.tokenService = tokenService;
        this.passwordEncoder = passwordEncoder;
        this.loginAttempts = loginAttempts;
    }

    @Transactional(noRollbackFor = InvalidCredentialsException.class)
    public AuthenticationResponse execute(LoginRequest request) {
        String email = normalizeEmail(request.email());

        loginAttempts.checkAllowed(email);

        Authenticable authenticable = authenticableResolver
                .resolveByEmail(email).orElseThrow(() -> {
                    loginAttempts.recordFailure(email);
                    return new InvalidCredentialsException(
                            "Invalid email or password");
                });

        if (!authenticable.canAuthenticate()) {
            loginAttempts.recordFailure(email);
            throw new InvalidCredentialsException("Account is not active");
        }

        if (!passwordEncoder.matches(request.password(),
                authenticable.getHashedPassword())) {
            loginAttempts.recordFailure(email);
            throw new InvalidCredentialsException("Invalid email or password");
        }

        loginAttempts.recordSuccess(email);

        var challenge = mfa.challengeIfEnabled(authenticable);
        if (challenge != null)
            return challenge;

        String accessToken = tokenService.generateAccessToken(authenticable);

        RefreshToken refreshToken = tokenService
                .generateRefreshToken(authenticable);
        refreshTokenRepository.save(refreshToken);

        AuthenticatedEntityResponse entityResponse = AuthenticatedEntityResponse
                .from(authenticable);
        return AuthenticationResponse.of(accessToken, refreshToken.getToken(),
                tokenService.getAccessTokenExpiration(), entityResponse);
    }

    private String normalizeEmail(String email) {
        if (email == null) {
            return null;
        }
        return email.trim().toLowerCase();
    }
}
