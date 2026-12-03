package com.diadsimulation.auth.core.port.input

import com.diadsimulation.auth.core.domain.model.AuthenticationTokens

interface AuthenticateUserInputPort {
    fun execute(
        email: String?,
        login: String?,
        password: String,
    ): AuthenticationTokens
}
