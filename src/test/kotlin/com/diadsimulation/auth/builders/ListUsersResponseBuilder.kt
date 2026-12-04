package com.diadsimulation.auth.builders

import com.diadsimulation.auth.app.adapter.input.rest.dtos.responses.ListUsersResponse
import com.diadsimulation.auth.core.domain.enums.UserRole
import com.diadsimulation.auth.core.domain.enums.UserRole.CANDIDATE
import com.diadsimulation.auth.core.domain.enums.UserStatus
import com.diadsimulation.auth.core.domain.enums.UserStatus.ACTIVE
import java.time.LocalDate
import java.time.OffsetDateTime
import java.util.UUID

fun buildListUsersResponse(
    userId: UUID = UUID.randomUUID(),
    name: String = "Diogo Ferreira",
    email: String = "candidate@diadsimulation.com",
    login: String = "dio123",
    role: UserRole = CANDIDATE,
    status: UserStatus = ACTIVE,
    phone: String? = null,
    cpf: String? = null,
    rg: String? = null,
    address: String? = null,
    birthDate: LocalDate? = null,
    createdAt: OffsetDateTime = OffsetDateTime.now(),
    updatedAt: OffsetDateTime = createdAt,
) = ListUsersResponse(
    userId = userId,
    name = name,
    email = email,
    login = login,
    role = role,
    status = status,
    phone = phone,
    cpf = cpf,
    rg = rg,
    address = address,
    birthDate = birthDate,
    createdAt = createdAt,
    updatedAt = updatedAt,
)
