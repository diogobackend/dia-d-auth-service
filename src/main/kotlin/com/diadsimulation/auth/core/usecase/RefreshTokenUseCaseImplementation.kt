package com.diadsimulation.auth.core.usecase

import com.diadsimulation.auth.core.common.Messages.INVALID_REFRESH_TOKEN
import com.diadsimulation.auth.core.common.Messages.USER_NOT_ACTIVE
import com.diadsimulation.auth.core.domain.model.AuthenticationTokens
import com.diadsimulation.auth.core.domain.model.RefreshToken
import com.diadsimulation.auth.core.port.input.RefreshTokenInputPort
import com.diadsimulation.auth.core.port.output.RefreshTokenGeneratorOutputPort
import com.diadsimulation.auth.core.port.output.RefreshTokenRepositoryOutputPort
import com.diadsimulation.auth.core.port.output.TokenGeneratorOutputPort
import com.diadsimulation.auth.core.port.output.UserRepositoryOutputPort
import com.diadsimulation.observability.annotation.LogExecution
import org.springframework.security.authentication.BadCredentialsException
import java.time.OffsetDateTime
import java.util.UUID

@LogExecution
open class RefreshTokenUseCaseImplementation(
    private val refreshTokenRepositoryOutputPort: RefreshTokenRepositoryOutputPort,
    private val refreshTokenGeneratorOutputPort: RefreshTokenGeneratorOutputPort,
    private val userRepositoryOutputPort: UserRepositoryOutputPort,
    private val tokenGeneratorOutputPort: TokenGeneratorOutputPort,
    private val refreshTokenExpirationMs: Long,
) : RefreshTokenInputPort {
    override fun execute(refreshToken: String): AuthenticationTokens {
        val now = OffsetDateTime.now()
        val tokenHash = refreshTokenGeneratorOutputPort.hash(refreshToken)

        val currentToken =
            refreshTokenRepositoryOutputPort.findByTokenHash(tokenHash)
                ?: throw BadCredentialsException(INVALID_REFRESH_TOKEN)

        if (!currentToken.isValid(now)) {
            throw BadCredentialsException(INVALID_REFRESH_TOKEN)
        }

        val user =
            userRepositoryOutputPort.findById(currentToken.userId)
                ?: throw BadCredentialsException(INVALID_REFRESH_TOKEN)

        if (user.status.name != ACTIVE_STATUS) {
            throw IllegalStateException(USER_NOT_ACTIVE)
        }

        val revoked =
            refreshTokenRepositoryOutputPort.revoke(
                refreshTokenId = currentToken.refreshTokenId,
                revokedAt = now,
            )

        if (!revoked) {
            throw BadCredentialsException(INVALID_REFRESH_TOKEN)
        }

        val newAccessToken =
            tokenGeneratorOutputPort.generate(
                userId = user.userId,
                role = user.role.name,
            )

        val newRefreshToken = refreshTokenGeneratorOutputPort.generate()

        refreshTokenRepositoryOutputPort.save(
            RefreshToken(
                refreshTokenId = UUID.randomUUID(),
                userId = user.userId,
                tokenHash = refreshTokenGeneratorOutputPort.hash(newRefreshToken),
                expiresAt = now.plusNanos(refreshTokenExpirationMs * 1_000_000),
                createdAt = now,
            ),
        )

        return AuthenticationTokens(
            accessToken = newAccessToken,
            refreshToken = newRefreshToken,
        )
    }

    private companion object {
        const val ACTIVE_STATUS = "ACTIVE"
    }
}
