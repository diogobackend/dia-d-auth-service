package com.diadsimulation.auth.app.adapter.input.rest.dtos.responses

import com.diadsimulation.auth.builders.buildListUsersResponse
import com.diadsimulation.auth.core.domain.enums.UserRole.CANDIDATE
import com.diadsimulation.auth.core.domain.enums.UserStatus.ACTIVE
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test
import java.time.LocalDate
import java.time.OffsetDateTime
import java.util.UUID

class ListUsersResponseTest {
    @Test
    fun `should create response with all fields`() {
        val response =
            buildListUsersResponse(
                userId = USER_ID,
                name = NAME,
                email = EMAIL,
                login = LOGIN,
                role = ROLE,
                status = STATUS,
                phone = PHONE,
                cpf = CPF,
                rg = RG,
                address = ADDRESS,
                birthDate = BIRTH_DATE,
                createdAt = CREATED_AT,
                updatedAt = UPDATED_AT,
            )

        assertEquals(USER_ID, response.userId)
        assertEquals(NAME, response.name)
        assertEquals(EMAIL, response.email)
        assertEquals(LOGIN, response.login)
        assertEquals(ROLE, response.role)
        assertEquals(STATUS, response.status)
        assertEquals(PHONE, response.phone)
        assertEquals(CPF, response.cpf)
        assertEquals(RG, response.rg)
        assertEquals(ADDRESS, response.address)
        assertEquals(BIRTH_DATE, response.birthDate)
        assertEquals(CREATED_AT, response.createdAt)
        assertEquals(UPDATED_AT, response.updatedAt)
    }

    @Test
    fun `should create response with null optional fields`() {
        val response =
            buildListUsersResponse(
                userId = USER_ID,
                name = NAME,
                email = EMAIL,
                login = LOGIN,
                role = ROLE,
                status = STATUS,
                createdAt = CREATED_AT,
                updatedAt = UPDATED_AT,
            )

        assertEquals(USER_ID, response.userId)
        assertEquals(NAME, response.name)
        assertEquals(EMAIL, response.email)
        assertEquals(LOGIN, response.login)
        assertEquals(ROLE, response.role)
        assertEquals(STATUS, response.status)
        assertEquals(CREATED_AT, response.createdAt)
        assertEquals(UPDATED_AT, response.updatedAt)

        assertNull(response.phone)
        assertNull(response.cpf)
        assertNull(response.rg)
        assertNull(response.address)
        assertNull(response.birthDate)
    }

    companion object {
        private val USER_ID = UUID.randomUUID()

        private const val NAME = "Diogo Ferreira"
        private const val EMAIL = "candidate@diadsimulation.com"
        private const val LOGIN = "dio123"
        private const val PHONE = "98999999999"
        private const val CPF = "12345678900"
        private const val RG = "123456789"
        private const val ADDRESS = "Test address"

        private val ROLE = CANDIDATE
        private val STATUS = ACTIVE

        private val BIRTH_DATE = LocalDate.of(2000, 1, 1)
        private val CREATED_AT = OffsetDateTime.now().minusDays(1)
        private val UPDATED_AT = CREATED_AT.plusDays(1)
    }
}
