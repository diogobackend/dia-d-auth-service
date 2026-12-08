package com.diadsimulation.auth.core.usecase

import com.diadsimulation.auth.core.port.input.LogoutInputPort
import com.diadsimulation.auth.core.port.output.RefreshTokenGeneratorOutputPort
import com.diadsimulation.auth.core.port.output.RefreshTokenRepositoryOutputPort
import com.diadsimulation.observability.annotation.LogExecution
import java.time.OffsetDateTime

@LogExecution
open class LogoutUseCaseImplementation(
    private val refreshTokenRepositoryOutputPort: RefreshTokenRepositoryOutputPort,
    private val refreshTokenGeneratorOutputPort: RefreshTokenGeneratorOutputPort,
) : LogoutInputPort {
    override fun execute(refreshToken: String) {
        val tokenHash = refreshTokenGeneratorOutputPort.hash(refreshToken)

        val currentToken =
            refreshTokenRepositoryOutputPort.findByTokenHash(tokenHash)
                ?: return

        if (currentToken.isRevoked()) {
            return
        }

        refreshTokenRepositoryOutputPort.revoke(
            refreshTokenId = currentToken.refreshTokenId,
            revokedAt = OffsetDateTime.now(),
        )
    }
}
