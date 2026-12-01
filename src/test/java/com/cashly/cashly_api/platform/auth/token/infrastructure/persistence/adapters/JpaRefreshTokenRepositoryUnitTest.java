package com.cashly.cashly_api.platform.auth.token.infrastructure.persistence.adapters;

import com.cashly.cashly_api.platform.auth.authentication.domain.valueobjects.AuthenticableType;
import com.cashly.cashly_api.platform.auth.token.infrastructure.persistence.entities.RefreshTokenEntity;
import com.cashly.cashly_api.platform.auth.token.infrastructure.persistence.adapters.JpaRefreshTokenRepository;
import com.cashly.cashly_api.platform.auth.token.infrastructure.persistence.repositories.SpringDataRefreshTokenRepository;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyString;
import org.mockito.ArgumentMatchers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;

import com.cashly.cashly_api.platform.auth.token.domain.entity.RefreshToken;
import com.cashly.cashly_api.platform.auth.token.domain.valueobjects.RefreshTokenId;
import com.cashly.cashly_api.platform.auth.user.domain.valueobjects.UserId;

@ExtendWith(MockitoExtension.class)
@DisplayName("JpaRefreshTokenRepository Unit Tests")
class JpaRefreshTokenRepositoryUnitTest {

    @Mock
    private SpringDataRefreshTokenRepository springDataRefreshTokenRepository;

    @InjectMocks
    private JpaRefreshTokenRepository jpaRefreshTokenRepository;

    private RefreshToken testRefreshToken;
    private RefreshTokenEntity testRefreshTokenEntity;
    private String testSubjectId;

    @BeforeEach
    void setUp() {
        testSubjectId = UUID.randomUUID().toString();
        testRefreshToken = new RefreshToken(RefreshTokenId.generate(),
                testSubjectId, AuthenticableType.USER,
                UUID.randomUUID().toString(), LocalDateTime.now().plusDays(7));

        testRefreshTokenEntity = RefreshTokenEntity
                .fromDomain(testRefreshToken);
    }

    @Test
    @DisplayName("should_SaveRefreshToken_When_NewTokenProvided")
    void should_SaveRefreshToken_When_NewTokenProvided() {
        when(springDataRefreshTokenRepository.findById(any(UUID.class)))
                .thenReturn(Optional.empty());
        when(springDataRefreshTokenRepository
                .save(any(RefreshTokenEntity.class)))
                .thenReturn(testRefreshTokenEntity);

        RefreshToken savedToken = jpaRefreshTokenRepository
                .save(testRefreshToken);

        assertNotNull(savedToken);
        assertEquals(testRefreshToken.getId(), savedToken.getId());
        assertEquals(
                com.cashly.cashly_api.platform.auth.token.domain.services.RefreshTokenHashing
                        .hash(testRefreshToken.getToken()),
                savedToken.getToken());
        verify(springDataRefreshTokenRepository, times(1))
                .findById(any(UUID.class));
        verify(springDataRefreshTokenRepository, times(1))
                .save(any(RefreshTokenEntity.class));
    }

    @Test
    @DisplayName("should_UpdateRefreshToken_When_ExistingTokenProvided")
    void should_UpdateRefreshToken_When_ExistingTokenProvided() {
        when(springDataRefreshTokenRepository.findById(any(UUID.class)))
                .thenReturn(Optional.of(testRefreshTokenEntity));
        when(springDataRefreshTokenRepository
                .save(any(RefreshTokenEntity.class)))
                .thenReturn(testRefreshTokenEntity);

        RefreshToken savedToken = jpaRefreshTokenRepository
                .save(testRefreshToken);

        assertNotNull(savedToken);
        verify(springDataRefreshTokenRepository, times(1))
                .findById(any(UUID.class));
        verify(springDataRefreshTokenRepository, times(1))
                .save(any(RefreshTokenEntity.class));
    }

    @Test
    @DisplayName("should_ThrowException_When_SavingNullRefreshToken")
    void should_ThrowException_When_SavingNullRefreshToken() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> jpaRefreshTokenRepository.save(null));

        assertEquals("RefreshToken cannot be null", exception.getMessage());
        verify(springDataRefreshTokenRepository, never()).save(any());
    }

    @Test
    @DisplayName("should_FindTokenByString_When_TokenExists")
    void should_FindTokenByString_When_TokenExists() {
        String tokenString = testRefreshToken.getToken();
        String hashed = com.cashly.cashly_api.platform.auth.token.domain.services.RefreshTokenHashing
                .hash(tokenString);
        when(springDataRefreshTokenRepository.findByToken(hashed))
                .thenReturn(Optional.of(testRefreshTokenEntity));

        Optional<RefreshToken> foundToken = jpaRefreshTokenRepository
                .findByToken(tokenString);

        assertTrue(foundToken.isPresent());
        assertEquals(hashed, foundToken.get().getToken());
        verify(springDataRefreshTokenRepository, times(1))
                .findByToken(anyString());
    }

    @Test
    @DisplayName("should_ReturnEmpty_When_TokenNotFound")
    void should_ReturnEmpty_When_TokenNotFound() {
        String tokenString = "nonexistent-token";
        String hashed = com.cashly.cashly_api.platform.auth.token.domain.services.RefreshTokenHashing
                .hash(tokenString);
        when(springDataRefreshTokenRepository.findByToken(hashed))
                .thenReturn(Optional.empty());

        Optional<RefreshToken> foundToken = jpaRefreshTokenRepository
                .findByToken(tokenString);

        assertFalse(foundToken.isPresent());
        verify(springDataRefreshTokenRepository, times(1))
                .findByToken(anyString());
    }

    @Test
    @DisplayName("should_ThrowException_When_FindingByNullToken")
    void should_ThrowException_When_FindingByNullToken() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> jpaRefreshTokenRepository.findByToken(null));

        assertEquals("Token cannot be null or empty", exception.getMessage());
        verify(springDataRefreshTokenRepository, never())
                .findByToken(anyString());
    }

    @Test
    @DisplayName("should_ThrowException_When_FindingByEmptyToken")
    void should_ThrowException_When_FindingByEmptyToken() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> jpaRefreshTokenRepository.findByToken(""));

        assertEquals("Token cannot be null or empty", exception.getMessage());
        verify(springDataRefreshTokenRepository, never())
                .findByToken(anyString());
    }

    @Test
    @DisplayName("should_FindTokensByUserId_When_TokensExist")
    void should_FindTokensByUserId_When_TokensExist() {
        UserId userId = UserId.from(testSubjectId);

        RefreshTokenEntity entity1 = testRefreshTokenEntity;
        RefreshTokenEntity entity2 = RefreshTokenEntity.fromDomain(
                new RefreshToken(RefreshTokenId.generate(), testSubjectId,
                        AuthenticableType.USER, UUID.randomUUID().toString(),
                        LocalDateTime.now().plusDays(7)));

        when(springDataRefreshTokenRepository.findBySubjectId(any(UUID.class)))
                .thenReturn(Arrays.asList(entity1, entity2));

        List<RefreshToken> tokens = jpaRefreshTokenRepository
                .findByUserId(userId);

        assertEquals(2, tokens.size());
        verify(springDataRefreshTokenRepository, times(1))
                .findBySubjectId(any(UUID.class));
    }

    @Test
    @DisplayName("should_ReturnEmptyList_When_NoTokensForUser")
    void should_ReturnEmptyList_When_NoTokensForUser() {
        UserId userId = UserId.generate();
        when(springDataRefreshTokenRepository
                .findBySubjectId(userId.getValue())).thenReturn(List.of());

        List<RefreshToken> tokens = jpaRefreshTokenRepository
                .findByUserId(userId);

        assertTrue(tokens.isEmpty());
        verify(springDataRefreshTokenRepository, times(1))
                .findBySubjectId(any(UUID.class));
    }

    @Test
    @DisplayName("should_ThrowException_When_FindingByNullUserId")
    void should_ThrowException_When_FindingByNullUserId() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> jpaRefreshTokenRepository.findByUserId(null));

        assertEquals("User ID cannot be null", exception.getMessage());
        verify(springDataRefreshTokenRepository, never())
                .findBySubjectId(any(UUID.class));
    }

    @Test
    @DisplayName("should_RevokeAllTokensByUserIdInBulk_When_Requested")
    void should_RevokeAllTokensByUserIdInBulk_When_Requested() {
        UserId userId = UserId.from(testSubjectId);
        UUID userUuid = UUID.fromString(testSubjectId);

        jpaRefreshTokenRepository.revokeAllByUserId(userId);

        verify(springDataRefreshTokenRepository, times(1))
                .revokeAllBySubjectId(userUuid);
        verify(springDataRefreshTokenRepository, never())
                .findBySubjectIdAndRevoked(any(UUID.class), anyBoolean());
        verify(springDataRefreshTokenRepository, never())
                .save(any(RefreshTokenEntity.class));
    }

    @Test
    @DisplayName("should_RevokeAllTokensBySubjectIdInBulk_When_Requested")
    void should_RevokeAllTokensBySubjectIdInBulk_When_Requested() {
        UUID userUuid = UUID.fromString(testSubjectId);

        jpaRefreshTokenRepository.revokeAllBySubjectId(testSubjectId);

        verify(springDataRefreshTokenRepository, times(1))
                .revokeAllBySubjectId(userUuid);
        verify(springDataRefreshTokenRepository, never())
                .findBySubjectIdAndRevoked(any(UUID.class), anyBoolean());
    }

    @Test
    @DisplayName("should_ThrowException_When_RevokingByNullUserId")
    void should_ThrowException_When_RevokingByNullUserId() {
        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> jpaRefreshTokenRepository.revokeAllByUserId(null));

        assertEquals("User ID cannot be null", exception.getMessage());
        verify(springDataRefreshTokenRepository, never())
                .revokeAllBySubjectId(any(UUID.class));
    }

    @Test
    @DisplayName("should_DeleteExpiredTokensInBulk_When_Called")
    void should_DeleteExpiredTokensInBulk_When_Called() {
        when(springDataRefreshTokenRepository
                .deleteExpiredBefore(ArgumentMatchers.any(LocalDateTime.class)))
                .thenReturn(2);

        jpaRefreshTokenRepository.deleteExpiredTokens();

        verify(springDataRefreshTokenRepository, times(1))
                .deleteExpiredBefore(ArgumentMatchers.any(LocalDateTime.class));
        verify(springDataRefreshTokenRepository, never()).findAll();
        verify(springDataRefreshTokenRepository, never())
                .delete(any(RefreshTokenEntity.class));
    }

    @Test
    @DisplayName("should_NotLoadAllTokens_When_DeletingExpired")
    void should_NotLoadAllTokens_When_DeletingExpired() {
        when(springDataRefreshTokenRepository
                .deleteExpiredBefore(ArgumentMatchers.any(LocalDateTime.class)))
                .thenReturn(0);

        jpaRefreshTokenRepository.deleteExpiredTokens();

        verify(springDataRefreshTokenRepository, never()).findAll();
    }

    private RefreshTokenEntity createExpiredTokenEntity() {
        RefreshTokenEntity entity = new RefreshTokenEntity();
        entity.setId(UUID.randomUUID());
        entity.setSubjectId(UUID.fromString(testSubjectId));
        entity.setSubjectType(AuthenticableType.USER);
        entity.setToken(UUID.randomUUID().toString());
        entity.setExpiresAt(LocalDateTime.now().minusDays(1));
        entity.setRevoked(false);
        entity.setCreatedAt(LocalDateTime.now().minusDays(7));
        return entity;
    }
}
