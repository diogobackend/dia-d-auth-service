package com.diadsimulation.auth.app.adapter.output.persistence.mappers

import com.diadsimulation.auth.app.adapter.output.persistence.entities.RefreshTokenEntity
import com.diadsimulation.auth.builders.buildRefreshToken
import com.diadsimulation.auth.builders.buildRefreshTokenEntity
import com.diadsimulation.auth.core.domain.model.RefreshToken
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.MethodSource
import java.time.OffsetDateTime
import java.util.UUID

class RefreshTokenMapperTest {
    @ParameterizedTest
    @MethodSource(REFRESH_TOKENS_SOURCE)
    fun `should map refresh token domain to entity`(refreshToken: RefreshToken) {
        val entity = RefreshTokenMapper.toEntity(refreshToken)

        assertEquals(refreshToken.refreshTokenId, entity.refreshTokenId)
        assertEquals(refreshToken.userId, entity.userId)
        assertEquals(refreshToken.tokenHash, entity.tokenHash)
        assertEquals(refreshToken.expiresAt, entity.expiresAt)
        assertEquals(refreshToken.revokedAt, entity.revokedAt)
        assertEquals(refreshToken.createdAt, entity.createdAt)
    }

    @ParameterizedTest
    @MethodSource(REFRESH_TOKEN_ENTITIES_SOURCE)
    fun `should map refresh token entity to domain`(entity: RefreshTokenEntity) {
        val refreshToken = RefreshTokenMapper.toDomain(entity)

        assertEquals(entity.refreshTokenId, refreshToken.refreshTokenId)
        assertEquals(entity.userId, refreshToken.userId)
        assertEquals(entity.tokenHash, refreshToken.tokenHash)
        assertEquals(entity.expiresAt, refreshToken.expiresAt)
        assertEquals(entity.revokedAt, refreshToken.revokedAt)
        assertEquals(entity.createdAt, refreshToken.createdAt)
    }

    companion object {
        private val REFRESH_TOKEN_ID = UUID.randomUUID()
        private val USER_ID = UUID.randomUUID()

        private const val TOKEN_HASH = "valid-refresh-token-hash"

        private val CREATED_AT = OffsetDateTime.now()
        private val EXPIRES_AT = CREATED_AT.plusDays(7)
        private val REVOKED_AT = CREATED_AT.plusDays(1)

        private const val REFRESH_TOKENS_SOURCE = "refreshTokens"
        private const val REFRESH_TOKEN_ENTITIES_SOURCE = "refreshTokenEntities"

        @JvmStatic
        fun refreshTokens() =
            listOf(
                buildRefreshToken(),
                buildRefreshToken(revokedAt = REVOKED_AT),
            )

        @JvmStatic
        fun refreshTokenEntities() =
            listOf(
                buildRefreshTokenEntity(
                    refreshTokenId = REFRESH_TOKEN_ID,
                    userId = USER_ID,
                    tokenHash = TOKEN_HASH,
                    expiresAt = EXPIRES_AT,
                    revokedAt = null,
                    createdAt = CREATED_AT,
                ),
                buildRefreshTokenEntity(
                    refreshTokenId = REFRESH_TOKEN_ID,
                    userId = USER_ID,
                    tokenHash = TOKEN_HASH,
                    expiresAt = EXPIRES_AT,
                    revokedAt = REVOKED_AT,
                    createdAt = CREATED_AT,
                ),
            )
    }
}
