package com.cashly.cashly_api.platform.auth.token.infrastructure.config;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Arrays;
import java.util.Date;
import java.util.Set;
import java.util.UUID;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;

import com.cashly.cashly_api.platform.auth.authentication.domain.entity.Authenticable;
import com.cashly.cashly_api.platform.auth.authentication.domain.valueobjects.AuthenticableType;
import com.cashly.cashly_api.platform.auth.token.domain.services.TokenService;
import com.cashly.cashly_api.platform.auth.token.domain.entity.RefreshToken;
import com.cashly.cashly_api.platform.auth.user.domain.entity.User;
import com.cashly.cashly_api.platform.auth.user.domain.valueobjects.Email;
import com.cashly.cashly_api.platform.auth.token.domain.valueobjects.RefreshTokenId;
import com.cashly.cashly_api.platform.auth.user.domain.valueobjects.UserId;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.PostConstruct;

@Service
public class JwtTokenService implements TokenService {

    private static final Set<String> INSECURE_DEFAULT_SECRETS = Set.of(
            "defaultSecretKeyThatIsAtLeast256BitsLongForHS256AlgorithmSecurity",
            "productionSecretKeyThatIsAtLeast256BitsLongForHS256AlgorithmSecurity");

    private final SecretKey secretKey;
    private final long accessTokenExpiration;
    private final long refreshTokenExpiration;
    private final String configuredSecret;

    @Autowired(required = false)
    private Environment environment;

    public JwtTokenService(
            @Value("${jwt.secret:defaultSecretKeyThatIsAtLeast256BitsLongForHS256Algorithm}") String secret,
            @Value("${jwt.access-token-expiration:900000}") long accessTokenExpiration,
            @Value("${jwt.refresh-token-expiration:604800000}") long refreshTokenExpiration) {
        if (secret == null || secret.isBlank()) {
            throw new IllegalStateException(
                    "jwt.secret must be configured and cannot be blank");
        }
        this.configuredSecret = secret;
        this.secretKey = Keys
                .hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        this.accessTokenExpiration = accessTokenExpiration;
        this.refreshTokenExpiration = refreshTokenExpiration;
    }

    @PostConstruct
    void rejectInsecureSecretInProduction() {
        if (environment == null) {
            return;
        }
        boolean production = Arrays.asList(environment.getActiveProfiles())
                .contains("production");
        if (production && INSECURE_DEFAULT_SECRETS.contains(configuredSecret)) {
            throw new IllegalStateException(
                    "Refusing to start in production with a default JWT secret; set JWT_SECRET");
        }
        if (production && configuredSecret.getBytes(StandardCharsets.UTF_8).length < 32) {
            throw new IllegalStateException(
                    "jwt.secret must be at least 256 bits (32 bytes) for HS256");
        }
    }

    @Override
    public String generateAccessToken(User user) {
        if (user == null) {
            throw new IllegalArgumentException("User cannot be null");
        }

        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + accessTokenExpiration);

        return Jwts.builder().subject(user.getId().getValue().toString())
                .claim("email", user.getEmail().getValue())
                .claim("type", AuthenticableType.USER.name())
                .claim("role", user.getRole().name())
                .issuedAt(now).expiration(expiryDate).signWith(secretKey)
                .compact();
    }

    @Override
    public String generateAccessToken(Authenticable authenticable) {
        if (authenticable == null) {
            throw new IllegalArgumentException("Authenticable cannot be null");
        }

        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + accessTokenExpiration);

        var builder = Jwts.builder().subject(authenticable.getSubjectId())
                .claim("email", authenticable.getEmail())
                .claim("type", authenticable.getType().name()).issuedAt(now);

        if (authenticable.getType() == AuthenticableType.USER) {
            builder.claim("role", authenticable.getRole().name());
        }

        return builder.expiration(expiryDate).signWith(secretKey).compact();
    }

    @Override
    public RefreshToken generateRefreshToken(User user) {
        if (user == null) {
            throw new IllegalArgumentException("User cannot be null");
        }

        String token = UUID.randomUUID().toString();
        LocalDateTime expiresAt = LocalDateTime.now()
                .plusSeconds(refreshTokenExpiration / 1000);

        return new RefreshToken(RefreshTokenId.generate(),
                user.getId().getValue().toString(), AuthenticableType.USER,
                token, expiresAt);
    }

    @Override
    public RefreshToken generateRefreshToken(Authenticable authenticable) {
        if (authenticable == null) {
            throw new IllegalArgumentException("Authenticable cannot be null");
        }

        String token = UUID.randomUUID().toString();
        LocalDateTime expiresAt = LocalDateTime.now()
                .plusSeconds(refreshTokenExpiration / 1000);

        return new RefreshToken(RefreshTokenId.generate(),
                authenticable.getSubjectId(), authenticable.getType(), token,
                expiresAt);
    }

    @Override
    public boolean validateToken(String token) {
        if (token == null || token.trim().isEmpty()) {
            return false;
        }

        try {
            Jwts.parser().verifyWith(secretKey).build()
                    .parseSignedClaims(token);
            return true;
        } catch (io.jsonwebtoken.security.SecurityException
                | io.jsonwebtoken.MalformedJwtException
                | io.jsonwebtoken.ExpiredJwtException
                | IllegalArgumentException e) {
            return false;
        }
    }

    @Override
    public ParsedToken parse(String token) {
        if (token == null || token.trim().isEmpty()) {
            throw new IllegalArgumentException("Token cannot be null or empty");
        }
        Claims claims = extractClaims(token);
        String type = claims.get("type", String.class);
        Date expiration = claims.getExpiration();
        return new ParsedToken(claims.getSubject(),
                type == null
                        ? AuthenticableType.USER
                        : AuthenticableType.valueOf(type),
                claims.get("email", String.class),
                expiration == null
                        ? null
                        : expiration.toInstant()
                                .atZone(ZoneId.systemDefault())
                                .toLocalDateTime());
    }

    @Override
    public UserId extractUserId(String token) {
        if (token == null || token.trim().isEmpty()) {
            throw new IllegalArgumentException("Token cannot be null or empty");
        }

        Claims claims = extractClaims(token);
        String userIdStr = claims.getSubject();
        return new UserId(UUID.fromString(userIdStr));
    }

    @Override
    public String extractSubjectId(String token) {
        if (token == null || token.trim().isEmpty()) {
            throw new IllegalArgumentException("Token cannot be null or empty");
        }

        Claims claims = extractClaims(token);
        return claims.getSubject();
    }

    @Override
    public AuthenticableType extractSubjectType(String token) {
        if (token == null || token.trim().isEmpty()) {
            throw new IllegalArgumentException("Token cannot be null or empty");
        }

        Claims claims = extractClaims(token);
        String type = claims.get("type", String.class);
        if (type == null) {
            return AuthenticableType.USER;
        }
        return AuthenticableType.valueOf(type);
    }

    @Override
    public Email extractEmail(String token) {
        if (token == null || token.trim().isEmpty()) {
            throw new IllegalArgumentException("Token cannot be null or empty");
        }

        Claims claims = extractClaims(token);
        String email = claims.get("email", String.class);
        return new Email(email);
    }

    @Override
    public LocalDateTime getExpirationDate(String token) {
        if (token == null || token.trim().isEmpty()) {
            throw new IllegalArgumentException("Token cannot be null or empty");
        }

        Claims claims = extractClaims(token);
        Date expiration = claims.getExpiration();
        return expiration.toInstant().atZone(ZoneId.systemDefault())
                .toLocalDateTime();
    }

    @Override
    public long getAccessTokenExpiration() {
        return accessTokenExpiration;
    }

    @Override
    public long getRefreshTokenExpiration() {
        return refreshTokenExpiration;
    }

    private Claims extractClaims(String token) {
        return Jwts.parser().verifyWith(secretKey).build()
                .parseSignedClaims(token).getPayload();
    }
}
