package com.diadsimulation.auth.core.domain.model

import java.time.OffsetDateTime
import java.util.UUID

data class RefreshToken(
    val refreshTokenId: UUID,
    val userId: UUID,
    val tokenHash: String,
    val expiresAt: OffsetDateTime,
    val revokedAt: OffsetDateTime? = null,
    val createdAt: OffsetDateTime,
) {
    fun isExpired(now: OffsetDateTime): Boolean = !expiresAt.isAfter(now)

    fun isRevoked(): Boolean = revokedAt != null

    fun isValid(now: OffsetDateTime): Boolean = !isExpired(now) && !isRevoked()
}
