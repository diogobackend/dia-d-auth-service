package com.diadsimulation.auth.app.adapter.input.rest.dtos.responses

import com.diadsimulation.auth.builders.buildUpdateUserResponse
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test
import java.time.LocalDate
import java.time.OffsetDateTime
import java.util.UUID

class UpdateUserResponseTest {
    @Test
    fun `should create response with all fields`() {
        val response =
            buildUpdateUserResponse(
                userId = USER_ID,
                name = NAME,
                email = EMAIL,
                login = LOGIN,
                phone = PHONE,
                cpf = CPF,
                rg = RG,
                address = ADDRESS,
                birthDate = BIRTH_DATE,
                updatedAt = UPDATED_AT,
            )

        assertEquals(USER_ID, response.userId)
        assertEquals(NAME, response.name)
        assertEquals(EMAIL, response.email)
        assertEquals(LOGIN, response.login)
        assertEquals(PHONE, response.phone)
        assertEquals(CPF, response.cpf)
        assertEquals(RG, response.rg)
        assertEquals(ADDRESS, response.address)
        assertEquals(BIRTH_DATE, response.birthDate)
        assertEquals(UPDATED_AT, response.updatedAt)
    }

    @Test
    fun `should create response with null optional fields`() {
        val response =
            buildUpdateUserResponse(
                userId = USER_ID,
                name = NAME,
                email = EMAIL,
                login = LOGIN,
                phone = null,
                cpf = null,
                rg = null,
                address = null,
                birthDate = null,
                updatedAt = UPDATED_AT,
            )

        assertEquals(USER_ID, response.userId)
        assertEquals(NAME, response.name)
        assertEquals(EMAIL, response.email)
        assertEquals(LOGIN, response.login)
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

        private val BIRTH_DATE = LocalDate.of(2000, 1, 1)
        private val UPDATED_AT = OffsetDateTime.now()
    }
}
