package com.diadsimulation.auth.core.port.input

import com.diadsimulation.auth.core.domain.model.AuthenticationTokens

interface RefreshTokenInputPort {
    fun execute(refreshToken: String): AuthenticationTokens
}
