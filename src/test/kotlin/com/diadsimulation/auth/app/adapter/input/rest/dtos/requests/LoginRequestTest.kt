package com.diadsimulation.auth.app.adapter.input.rest.dtos.requests

import com.diadsimulation.auth.builders.buildLoginRequest
import com.diadsimulation.auth.core.common.Messages.INVALID_LOGIN_PARAMS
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

class LoginRequestTest {
    @Test
    fun `should create request with default values`() {
        val request = LoginRequest(password = PASSWORD)

        assertNull(request.email)
        assertNull(request.login)
        assertEquals(PASSWORD, request.password)

        assertInvalidLoginParams(request)
    }

    @Test
    fun `should create request with all fields`() {
        val request =
            buildLoginRequest(
                email = EMAIL,
                login = LOGIN,
                password = PASSWORD,
            )

        assertEquals(EMAIL, request.email)
        assertEquals(LOGIN, request.login)
        assertEquals(PASSWORD, request.password)

        assertInvalidLoginParams(request)
    }

    @ParameterizedTest
    @MethodSource(VALID_REQUESTS_SOURCE)
    fun `should accept request with exactly one valid identifier`(
        request: LoginRequest,
    ) {
        assertTrue(request.isValid)
        assertTrue(validator.validate(request).isEmpty())
    }

    @ParameterizedTest
    @MethodSource(INVALID_REQUESTS_SOURCE)
    fun `should reject request without valid identifiers`(
        request: LoginRequest,
    ) {
        assertInvalidLoginParams(request)
    }

    @Test
    fun `should reject request with both identifiers`() {
        val request =
            buildLoginRequest(
                email = EMAIL,
                login = LOGIN,
                password = PASSWORD,
            )

        assertInvalidLoginParams(request)
    }

    @ParameterizedTest
    @MethodSource(INVALID_EMAIL_REQUESTS_SOURCE)
    fun `should reject request with invalid email`(
        request: LoginRequest,
    ) {
        assertTrue(request.isValid)

        assertViolation(
            request = request,
            field = EMAIL_FIELD,
            messageTemplate = INVALID_EMAIL_MESSAGE_TEMPLATE,
        )
    }

    @ParameterizedTest
    @MethodSource(INVALID_PASSWORD_REQUESTS_SOURCE)
    fun `should reject request with blank password`(
        request: LoginRequest,
    ) {
        assertTrue(request.isValid)

        assertViolation(
            request = request,
            field = PASSWORD_FIELD,
            messageTemplate = BLANK_PASSWORD_MESSAGE_TEMPLATE,
        )
    }

    @Test
    fun `should consider whitespace email as absent but reject its format`() {
        val request =
            buildLoginRequest(
                email = BLANK,
                login = LOGIN,
            )

        assertTrue(request.isValid)

        assertViolation(
            request = request,
            field = EMAIL_FIELD,
            messageTemplate = INVALID_EMAIL_MESSAGE_TEMPLATE,
        )
    }

    private fun assertInvalidLoginParams(request: LoginRequest) {
        assertFalse(request.isValid)

        val violations = validator.validate(request)

        assertTrue(
            violations.any {
                it.propertyPath.toString() == VALID_FIELD &&
                        it.message == INVALID_LOGIN_PARAMS
            },
        )
    }

    private fun assertViolation(
        request: LoginRequest,
        field: String,
        messageTemplate: String,
    ) {
        val violations = validator.validate(request)

        assertEquals(1, violations.size)

        val violation = violations.single()

        assertEquals(field, violation.propertyPath.toString())
        assertEquals(messageTemplate, violation.messageTemplate)
    }

    companion object {
        private const val EMAIL = "candidate@diadsimulation.com"
        private const val LOGIN = "dio123"
        private const val PASSWORD = "Diad@123456"

        private const val EMPTY = ""
        private const val BLANK = "   "

        private const val INVALID_EMAIL = "invalid-email"
        private const val EMAIL_WITHOUT_DOMAIN = "candidate@"
        private const val EMAIL_WITHOUT_USERNAME = "@diadsimulation.com"

        private const val EMAIL_FIELD = "email"
        private const val PASSWORD_FIELD = "password"
        private const val VALID_FIELD = "valid"

        private const val INVALID_EMAIL_MESSAGE_TEMPLATE =
            "{jakarta.validation.constraints.Email.message}"

        private const val BLANK_PASSWORD_MESSAGE_TEMPLATE =
            "{jakarta.validation.constraints.NotBlank.message}"

        private const val VALID_REQUESTS_SOURCE =
            "validRequests"

        private const val INVALID_REQUESTS_SOURCE =
            "invalidRequests"

        private const val INVALID_EMAIL_REQUESTS_SOURCE =
            "invalidEmailRequests"

        private const val INVALID_PASSWORD_REQUESTS_SOURCE =
            "invalidPasswordRequests"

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
                buildLoginRequest(email = EMAIL),
                buildLoginRequest(login = LOGIN),
                buildLoginRequest(
                    email = EMAIL,
                    login = EMPTY,
                ),
                buildLoginRequest(
                    email = EMAIL,
                    login = BLANK,
                ),
                buildLoginRequest(
                    email = EMPTY,
                    login = LOGIN,
                ),
            )

        @JvmStatic
        fun invalidRequests() =
            listOf(
                buildLoginRequest(),
                buildLoginRequest(email = EMPTY),
                buildLoginRequest(email = BLANK),
                buildLoginRequest(login = EMPTY),
                buildLoginRequest(login = BLANK),
                buildLoginRequest(
                    email = EMPTY,
                    login = EMPTY,
                ),
                buildLoginRequest(
                    email = BLANK,
                    login = BLANK,
                ),
                buildLoginRequest(
                    email = EMPTY,
                    login = BLANK,
                ),
                buildLoginRequest(
                    email = BLANK,
                    login = EMPTY,
                ),
            )

        @JvmStatic
        fun invalidEmailRequests() =
            listOf(
                buildLoginRequest(email = INVALID_EMAIL),
                buildLoginRequest(email = EMAIL_WITHOUT_DOMAIN),
                buildLoginRequest(email = EMAIL_WITHOUT_USERNAME),
            )

        @JvmStatic
        fun invalidPasswordRequests() =
            listOf(
                buildLoginRequest(
                    email = EMAIL,
                    password = EMPTY,
                ),
                buildLoginRequest(
                    email = EMAIL,
                    password = BLANK,
                ),
                buildLoginRequest(
                    login = LOGIN,
                    password = EMPTY,
                ),
                buildLoginRequest(
                    login = LOGIN,
                    password = BLANK,
                ),
            )
    }
}