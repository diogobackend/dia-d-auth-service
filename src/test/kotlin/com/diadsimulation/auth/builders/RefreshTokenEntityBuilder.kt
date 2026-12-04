package com.diadsimulation.auth.builders

import com.diadsimulation.auth.app.adapter.output.persistence.entities.RefreshTokenEntity
import java.time.OffsetDateTime
import java.util.UUID

fun buildRefreshTokenEntity(
    refreshTokenId: UUID = UUID.randomUUID(),
    userId: UUID = UUID.randomUUID(),
    tokenHash: String = "valid-refresh-token-hash",
    createdAt: OffsetDateTime = OffsetDateTime.now(),
    expiresAt: OffsetDateTime = createdAt.plusDays(7),
    revokedAt: OffsetDateTime? = null,
) = RefreshTokenEntity(
    refreshTokenId = refreshTokenId,
    userId = userId,
    tokenHash = tokenHash,
    expiresAt = expiresAt,
    revokedAt = revokedAt,
    createdAt = createdAt,
)
