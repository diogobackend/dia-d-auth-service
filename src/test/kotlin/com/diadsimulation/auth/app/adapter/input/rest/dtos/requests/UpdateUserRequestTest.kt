package com.diadsimulation.auth.app.adapter.input.rest.dtos.requests

import com.diadsimulation.auth.builders.buildUpdateUserRequest
import com.diadsimulation.auth.core.common.Messages.INVALID_USER_UPDATE_PARAMS
import jakarta.validation.Validation
import jakarta.validation.Validator
import jakarta.validation.ValidatorFactory
import org.junit.jupiter.api.AfterAll
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.MethodSource
import java.time.LocalDate

class UpdateUserRequestTest {
    @Test
    fun `should create request with default values`() {
        val request = UpdateUserRequest()

        assertNull(request.name)
        assertNull(request.email)
        assertNull(request.login)
        assertNull(request.password)
        assertNull(request.phone)
        assertNull(request.cpf)
        assertNull(request.rg)
        assertNull(request.address)
        assertNull(request.birthDate)

        assertInvalidRequest(request)
    }

    @Test
    fun `should create request with all fields`() {
        val request =
            buildUpdateUserRequest(
                name = NAME,
                email = EMAIL,
                login = LOGIN,
                password = PASSWORD,
                phone = PHONE,
                cpf = CPF,
                rg = RG,
                address = ADDRESS,
                birthDate = BIRTH_DATE,
            )

        assertEquals(NAME, request.name)
        assertEquals(EMAIL, request.email)
        assertEquals(LOGIN, request.login)
        assertEquals(PASSWORD, request.password)
        assertEquals(PHONE, request.phone)
        assertEquals(CPF, request.cpf)
        assertEquals(RG, request.rg)
        assertEquals(ADDRESS, request.address)
        assertEquals(BIRTH_DATE, request.birthDate)

        assertValidRequest(request)
    }

    @ParameterizedTest
    @MethodSource(VALID_REQUESTS_SOURCE)
    fun `should accept request with at least one valid field`(
        request: UpdateUserRequest,
    ) {
        assertValidRequest(request)
    }

    @ParameterizedTest
    @MethodSource(INVALID_REQUESTS_SOURCE)
    fun `should reject request without valid fields`(
        request: UpdateUserRequest,
    ) {
        assertInvalidRequest(request)
    }

    private fun assertValidRequest(request: UpdateUserRequest) {
        assertTrue(request.isValid)
        assertTrue(validator.validate(request).isEmpty())
    }

    private fun assertInvalidRequest(request: UpdateUserRequest) {
        assertFalse(request.isValid)

        val violations = validator.validate(request)

        assertEquals(1, violations.size)

        val violation = violations.single()

        assertEquals(VALID_FIELD, violation.propertyPath.toString())
        assertEquals(INVALID_USER_UPDATE_PARAMS, violation.message)
    }

    companion object {
        private const val NAME = "Diogo Ferreira"
        private const val EMAIL = "candidate@diadsimulation.com"
        private const val LOGIN = "dio123"
        private const val PASSWORD = "Diad@123456"
        private const val PHONE = "98999999999"
        private const val CPF = "12345678900"
        private const val RG = "123456789"
        private const val ADDRESS = "Test address"

        private const val EMPTY = ""
        private const val BLANK = "   "
        private const val VALID_FIELD = "valid"

        private const val VALID_REQUESTS_SOURCE = "validRequests"
        private const val INVALID_REQUESTS_SOURCE = "invalidRequests"

        private val BIRTH_DATE = LocalDate.of(2000, 1, 1)

        private lateinit var validatorFactory: ValidatorFactory
        private lateinit var validator: Validator

        @JvmStatic
        @BeforeAll
        fun setUp() {
            validatorFactory = Validation.buildDefaultValidatorFactory()
            validator = validatorFactory.validator
        }

        @JvmStatic
        @AfterAll
        fun tearDown() {
            validatorFactory.close()
        }

        @JvmStatic
        fun validRequests() =
            listOf(
                buildUpdateUserRequest(name = NAME),
                buildUpdateUserRequest(email = EMAIL),
                buildUpdateUserRequest(login = LOGIN),
                buildUpdateUserRequest(password = PASSWORD),
                buildUpdateUserRequest(phone = PHONE),
                buildUpdateUserRequest(cpf = CPF),
                buildUpdateUserRequest(rg = RG),
                buildUpdateUserRequest(address = ADDRESS),
                buildUpdateUserRequest(birthDate = BIRTH_DATE),
                buildUpdateUserRequest(
                    name = BLANK,
                    email = EMAIL,
                ),
                buildUpdateUserRequest(
                    name = EMPTY,
                    birthDate = BIRTH_DATE,
                ),
            )

        @JvmStatic
        fun invalidRequests() =
            listOf(
                buildUpdateUserRequest(),
                buildUpdateUserRequest(name = EMPTY),
                buildUpdateUserRequest(email = EMPTY),
                buildUpdateUserRequest(login = EMPTY),
                buildUpdateUserRequest(password = EMPTY),
                buildUpdateUserRequest(phone = EMPTY),
                buildUpdateUserRequest(cpf = EMPTY),
                buildUpdateUserRequest(rg = EMPTY),
                buildUpdateUserRequest(address = EMPTY),
                buildUpdateUserRequest(name = BLANK),
                buildUpdateUserRequest(email = BLANK),
                buildUpdateUserRequest(login = BLANK),
                buildUpdateUserRequest(password = BLANK),
                buildUpdateUserRequest(phone = BLANK),
                buildUpdateUserRequest(cpf = BLANK),
                buildUpdateUserRequest(rg = BLANK),
                buildUpdateUserRequest(address = BLANK),
                buildUpdateUserRequest(
                    name = BLANK,
                    email = BLANK,
                    login = BLANK,
                    password = BLANK,
                    phone = BLANK,
                    cpf = BLANK,
                    rg = BLANK,
                    address = BLANK,
                ),
            )
    }
}