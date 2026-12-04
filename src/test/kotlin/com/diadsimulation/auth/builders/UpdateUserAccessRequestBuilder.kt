package com.diadsimulation.auth.builders

import com.diadsimulation.auth.app.adapter.input.rest.dtos.requests.UpdateUserAccessRequest
import com.diadsimulation.auth.core.domain.enums.UserRole
import com.diadsimulation.auth.core.domain.enums.UserStatus

fun buildUpdateUserAccessRequest(
    role: UserRole? = null,
    status: UserStatus? = null,
) = UpdateUserAccessRequest(
    role = role,
    status = status,
)
