package com.diadsimulation.auth.builders

import com.diadsimulation.auth.core.domain.model.AuthenticationTokens

fun buildAuthenticationTokens(
    accessToken: String = "valid-access-token",
    refreshToken: String = "valid-refresh-token",
) = AuthenticationTokens(
    accessToken = accessToken,
    refreshToken = refreshToken,
)
