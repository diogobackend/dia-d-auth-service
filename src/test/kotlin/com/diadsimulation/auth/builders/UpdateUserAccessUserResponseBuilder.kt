package com.diadsimulation.auth.builders

import com.diadsimulation.auth.app.adapter.input.rest.dtos.responses.UpdateUserAccessUserResponse
import com.diadsimulation.auth.core.domain.enums.UserRole
import com.diadsimulation.auth.core.domain.enums.UserRole.CANDIDATE
import com.diadsimulation.auth.core.domain.enums.UserStatus
import com.diadsimulation.auth.core.domain.enums.UserStatus.ACTIVE
import java.time.LocalDate
import java.time.OffsetDateTime
import java.util.UUID

fun buildUpdateUserAccessUserResponse(
    userId: UUID = UUID.randomUUID(),
    name: String = "Diogo Ferreira",
    email: String = "candidate@diadsimulation.com",
    role: UserRole = CANDIDATE,
    status: UserStatus = ACTIVE,
    birthDate: LocalDate? = null,
    updatedAt: OffsetDateTime = OffsetDateTime.now(),
) = UpdateUserAccessUserResponse(
    userId = userId,
    name = name,
    email = email,
    role = role,
    status = status,
    birthDate = birthDate,
    updatedAt = updatedAt,
)
