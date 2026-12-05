package com.diadsimulation.auth.builders

import com.diadsimulation.auth.app.adapter.input.rest.dtos.requests.LogoutRequest

fun buildLogoutRequest(refreshToken: String = "valid-refresh-token") =
    LogoutRequest(
        refreshToken = refreshToken,
    )
