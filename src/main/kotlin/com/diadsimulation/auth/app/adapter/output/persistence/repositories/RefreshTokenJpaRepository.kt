package com.diadsimulation.auth.app.adapter.output.persistence.repositories

import com.diadsimulation.auth.app.adapter.output.persistence.entities.RefreshTokenEntity
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import org.springframework.stereotype.Repository
import java.time.OffsetDateTime
import java.util.UUID

@Repository
interface RefreshTokenJpaRepository : JpaRepository<RefreshTokenEntity, UUID> {
    fun findByTokenHash(tokenHash: String): RefreshTokenEntity?

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query(
        """
        UPDATE RefreshTokenEntity r
        SET r.revokedAt = :revokedAt
        WHERE r.refreshTokenId = :refreshTokenId
        AND r.revokedAt IS NULL
        """,
    )
    fun revoke(
        @Param("refreshTokenId") refreshTokenId: UUID,
        @Param("revokedAt") revokedAt: OffsetDateTime,
    ): Int

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query(
        """
        UPDATE RefreshTokenEntity r
        SET r.revokedAt = :revokedAt
        WHERE r.userId = :userId
        AND r.revokedAt IS NULL
        """,
    )
    fun revokeAllByUserId(
        @Param("userId") userId: UUID,
        @Param("revokedAt") revokedAt: OffsetDateTime,
    ): Int
}
