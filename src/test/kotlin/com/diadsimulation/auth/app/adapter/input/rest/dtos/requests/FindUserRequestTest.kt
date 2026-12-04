package com.diadsimulation.auth.app.adapter.input.rest.dtos.requests

import com.diadsimulation.auth.builders.buildFindUserRequest
import com.diadsimulation.auth.core.common.Messages.INVALID_USER_SEARCH_PARAMS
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
import java.util.UUID

class FindUserRequestTest {
    @Test
    fun `should create request with default values`() {
        val request = FindUserRequest()

        assertNull(request.userId)
        assertNull(request.email)
        assertNull(request.login)
        assertNull(request.cpf)
        assertNull(request.rg)

        assertInvalidRequest(request)
    }

    @Test
    fun `should create request with all fields`() {
        val request =
            buildFindUserRequest(
                userId = USER_ID,
                email = EMAIL,
                login = LOGIN,
                cpf = CPF,
                rg = RG,
            )

        assertEquals(USER_ID, request.userId)
        assertEquals(EMAIL, request.email)
        assertEquals(LOGIN, request.login)
        assertEquals(CPF, request.cpf)
        assertEquals(RG, request.rg)

        assertInvalidRequest(request)
    }

    @ParameterizedTest
    @MethodSource(VALID_REQUESTS_SOURCE)
    fun `should accept request with exactly one valid field`(
        request: FindUserRequest,
    ) {
        assertValidRequest(request)
    }

    @ParameterizedTest
    @MethodSource(INVALID_REQUESTS_SOURCE)
    fun `should reject request without valid fields`(
        request: FindUserRequest,
    ) {
        assertInvalidRequest(request)
    }

    @ParameterizedTest
    @MethodSource(MULTIPLE_FIELDS_REQUESTS_SOURCE)
    fun `should reject request with multiple valid fields`(
        request: FindUserRequest,
    ) {
        assertInvalidRequest(request)
    }

    private fun assertValidRequest(request: FindUserRequest) {
        assertTrue(request.isValid)
        assertTrue(validator.validate(request).isEmpty())
    }

    private fun assertInvalidRequest(request: FindUserRequest) {
        assertFalse(request.isValid)

        val violations = validator.validate(request)

        assertEquals(1, violations.size)

        val violation = violations.single()

        assertEquals(VALID_FIELD, violation.propertyPath.toString())
        assertEquals(INVALID_USER_SEARCH_PARAMS, violation.message)
    }

    companion object {
        private val USER_ID = UUID.randomUUID()

        private const val EMAIL = "candidate@diadsimulation.com"
        private const val LOGIN = "dio123"
        private const val CPF = "12345678900"
        private const val RG = "123456789"

        private const val EMPTY = ""
        private const val BLANK = "   "
        private const val VALID_FIELD = "valid"

        private const val VALID_REQUESTS_SOURCE = "validRequests"
        private const val INVALID_REQUESTS_SOURCE = "invalidRequests"
        private const val MULTIPLE_FIELDS_REQUESTS_SOURCE = "multipleFieldsRequests"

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
                buildFindUserRequest(userId = USER_ID),
                buildFindUserRequest(email = EMAIL),
                buildFindUserRequest(login = LOGIN),
                buildFindUserRequest(cpf = CPF),
                buildFindUserRequest(rg = RG),
                buildFindUserRequest(
                    userId = USER_ID,
                    email = BLANK,
                    login = EMPTY,
                    cpf = BLANK,
                    rg = EMPTY,
                ),
                buildFindUserRequest(
                    email = EMAIL,
                    login = BLANK,
                ),
                buildFindUserRequest(
                    login = LOGIN,
                    email = EMPTY,
                ),
                buildFindUserRequest(
                    cpf = CPF,
                    rg = BLANK,
                ),
                buildFindUserRequest(
                    rg = RG,
                    cpf = EMPTY,
                ),
            )

        @JvmStatic
        fun invalidRequests() =
            listOf(
                buildFindUserRequest(),
                buildFindUserRequest(email = EMPTY),
                buildFindUserRequest(login = EMPTY),
                buildFindUserRequest(cpf = EMPTY),
                buildFindUserRequest(rg = EMPTY),
                buildFindUserRequest(email = BLANK),
                buildFindUserRequest(login = BLANK),
                buildFindUserRequest(cpf = BLANK),
                buildFindUserRequest(rg = BLANK),
                buildFindUserRequest(
                    email = EMPTY,
                    login = EMPTY,
                    cpf = EMPTY,
                    rg = EMPTY,
                ),
                buildFindUserRequest(
                    email = BLANK,
                    login = BLANK,
                    cpf = BLANK,
                    rg = BLANK,
                ),
            )

        @JvmStatic
        fun multipleFieldsRequests() =
            listOf(
                buildFindUserRequest(
                    userId = USER_ID,
                    email = EMAIL,
                ),
                buildFindUserRequest(
                    userId = USER_ID,
                    login = LOGIN,
                ),
                buildFindUserRequest(
                    userId = USER_ID,
                    cpf = CPF,
                ),
                buildFindUserRequest(
                    userId = USER_ID,
                    rg = RG,
                ),
                buildFindUserRequest(
                    email = EMAIL,
                    login = LOGIN,
                ),
                buildFindUserRequest(
                    email = EMAIL,
                    cpf = CPF,
                ),
                buildFindUserRequest(
                    email = EMAIL,
                    rg = RG,
                ),
                buildFindUserRequest(
                    login = LOGIN,
                    cpf = CPF,
                ),
                buildFindUserRequest(
                    login = LOGIN,
                    rg = RG,
                ),
                buildFindUserRequest(
                    cpf = CPF,
                    rg = RG,
                ),
                buildFindUserRequest(
                    userId = USER_ID,
                    email = EMAIL,
                    login = LOGIN,
                    cpf = CPF,
                    rg = RG,
                ),
            )
    }
}