package com.diadsimulation.auth.core.domain.model

data class AuthenticationTokens(
    val accessToken: String,
    val refreshToken: String,
)
