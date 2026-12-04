package com.diadsimulation.auth.builders

import com.diadsimulation.auth.app.adapter.input.rest.dtos.requests.RefreshTokenRequest

fun buildRefreshTokenRequest(refreshToken: String = "valid-refresh-token") =
    RefreshTokenRequest(
        refreshToken = refreshToken,
    )
