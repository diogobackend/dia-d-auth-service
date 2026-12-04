package com.diadsimulation.auth.app.adapter.input.rest.controllers

import com.diadsimulation.auth.app.adapter.input.rest.security.UserAccessAuthorization
import com.diadsimulation.auth.builders.buildFindUserRequest
import com.diadsimulation.auth.builders.buildListUsersRequest
import com.diadsimulation.auth.builders.buildPagedResult
import com.diadsimulation.auth.builders.buildRegisterUserRequest
import com.diadsimulation.auth.builders.buildUpdateUserAccessRequest
import com.diadsimulation.auth.builders.buildUpdateUserRequest
import com.diadsimulation.auth.builders.buildUser
import com.diadsimulation.auth.core.domain.enums.UserRole
import com.diadsimulation.auth.core.domain.enums.UserStatus
import com.diadsimulation.auth.core.domain.model.User
import com.diadsimulation.auth.core.domain.model.UserSearchCriteria
import com.diadsimulation.auth.core.port.input.DeleteUserInputPort
import com.diadsimulation.auth.core.port.input.FindUserInputPort
import com.diadsimulation.auth.core.port.input.ListUsersInputPort
import com.diadsimulation.auth.core.port.input.RegisterUserInputPort
import com.diadsimulation.auth.core.port.input.UpdateUserAccessInputPort
import com.diadsimulation.auth.core.port.input.UpdateUserInputPort
import io.mockk.Called
import io.mockk.every
import io.mockk.impl.annotations.InjectMockKs
import io.mockk.impl.annotations.MockK
import io.mockk.junit5.MockKExtension
import io.mockk.justRun
import io.mockk.slot
import io.mockk.verify
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.springframework.http.HttpStatus.CREATED
import org.springframework.http.HttpStatus.OK
import org.springframework.security.access.AccessDeniedException
import java.util.UUID

@ExtendWith(MockKExtension::class)
class UserControllerTest {
    @MockK
    private lateinit var registerUserInputPort: RegisterUserInputPort

    @MockK
    private lateinit var listUsersInputPort: ListUsersInputPort

    @MockK
    private lateinit var findUserInputPort: FindUserInputPort

    @MockK
    private lateinit var updateUserInputPort: UpdateUserInputPort

    @MockK
    private lateinit var deleteUserInputPort: DeleteUserInputPort

    @MockK
    private lateinit var updateUserAccessInputPort: UpdateUserAccessInputPort

    @MockK
    private lateinit var userAccessAuthorization: UserAccessAuthorization

    @InjectMockKs
    private lateinit var controller: UserController

    @Test
    fun `should register user successfully`() {
        val request = buildRegisterUserRequest()
        val user = buildUser()
        val userSlot = slot<User>()

        every {
            registerUserInputPort.execute(capture(userSlot))
        } returns user

        val response = controller.register(request)

        assertEquals(CREATED, response.statusCode)
        assertNotNull(response.body)
        assertEquals(request.name, userSlot.captured.name)
        assertEquals(request.email, userSlot.captured.email.value)
        assertEquals(request.login, userSlot.captured.login.value)

        verify(exactly = 1) {
            registerUserInputPort.execute(any())
        }
    }

    @Test
    fun `should list users successfully`() {
        val request = buildListUsersRequest()
        val user = buildUser()
        val criteriaSlot = slot<UserSearchCriteria>()

        val result =
            buildPagedResult(
                content = listOf(user),
                page = PAGE,
                size = SIZE,
                totalElements = TOTAL_ELEMENTS,
                totalPages = TOTAL_PAGES,
            )

        every {
            userAccessAuthorization.getListAccess()
        } returns Pair(null, null)

        every {
            listUsersInputPort.execute(capture(criteriaSlot))
        } returns result

        val response = controller.listUsers(request)

        assertEquals(OK, response.statusCode)

        val body = requireNotNull(response.body)
        val criteria = criteriaSlot.captured

        assertEquals(PAGE, body.page)
        assertEquals(SIZE, body.size)
        assertEquals(TOTAL_ELEMENTS, body.totalElements)
        assertEquals(TOTAL_PAGES, body.totalPages)
        assertEquals(1, body.totalElementsThisPage)
        assertEquals(1, body.content.size)

        assertEquals(request.page, criteria.page)
        assertEquals(request.size, criteria.size)
        assertEquals(request.sortBy, criteria.sortBy)
        assertEquals(request.direction.name, criteria.direction.name)
        assertEquals(request.filterBy, criteria.filterBy)
        assertEquals(request.filterValue, criteria.filterValue)
        assertEquals(request.name, criteria.name)
        assertEquals(request.email, criteria.email)
        assertEquals(request.login, criteria.login)
        assertEquals(request.phone, criteria.phone)
        assertEquals(request.cpf, criteria.cpf)
        assertEquals(request.rg, criteria.rg)
        assertEquals(request.address, criteria.address)
        assertEquals(request.role, criteria.role)
        assertEquals(request.status, criteria.status)
        assertEquals(request.dateField, criteria.dateField)
        assertEquals(request.dateFrom, criteria.dateFrom)
        assertEquals(request.dateTo, criteria.dateTo)
        assertEquals(request.dateExact, criteria.dateExact)
        assertEquals(request.birthDate, criteria.birthDate)
        assertEquals(request.createdAt, criteria.createdAt)
        assertEquals(request.updatedAt, criteria.updatedAt)

        verify(exactly = 1) {
            userAccessAuthorization.getListAccess()
            listUsersInputPort.execute(any())
        }
    }

    @Test
    fun `should list users with empty result`() {
        val request = buildListUsersRequest()

        val result =
            buildPagedResult<User>(
                content = emptyList(),
                page = PAGE,
                size = SIZE,
                totalElements = 0L,
                totalPages = 0,
            )

        every {
            userAccessAuthorization.getListAccess()
        } returns Pair(null, null)

        every {
            listUsersInputPort.execute(any())
        } returns result

        val response = controller.listUsers(request)

        assertEquals(OK, response.statusCode)

        val body = requireNotNull(response.body)

        assertEquals(0, body.content.size)
        assertEquals(0, body.totalElementsThisPage)

        verify(exactly = 1) {
            userAccessAuthorization.getListAccess()
            listUsersInputPort.execute(any())
        }
    }

    @Test
    fun `should find user successfully`() {
        val request = buildFindUserRequest(userId = USER_ID)
        val user = buildUser(userId = USER_ID)

        every {
            findUserInputPort.execute(
                userId = request.userId,
                email = request.email,
                login = request.login,
                cpf = request.cpf,
                rg = request.rg,
            )
        } returns user

        justRun {
            userAccessAuthorization.authorize(USER_ID)
        }

        val response = controller.findUser(request)

        assertEquals(OK, response.statusCode)
        assertNotNull(response.body)

        verify(exactly = 1) {
            findUserInputPort.execute(
                userId = request.userId,
                email = request.email,
                login = request.login,
                cpf = request.cpf,
                rg = request.rg,
            )

            userAccessAuthorization.authorize(USER_ID)
        }
    }

    @Test
    fun `should reject finding unauthorized user`() {
        val request = buildFindUserRequest(userId = USER_ID)
        val user = buildUser(userId = USER_ID)

        every {
            findUserInputPort.execute(
                userId = request.userId,
                email = request.email,
                login = request.login,
                cpf = request.cpf,
                rg = request.rg,
            )
        } returns user

        every {
            userAccessAuthorization.authorize(USER_ID)
        } throws AccessDeniedException(ACCESS_DENIED)

        assertThrows(AccessDeniedException::class.java) {
            controller.findUser(request)
        }

        verify(exactly = 1) {
            userAccessAuthorization.authorize(USER_ID)
        }
    }

    @Test
    fun `should update user successfully`() {
        val request = buildUpdateUserRequest(name = NAME)

        val user =
            buildUser(
                userId = USER_ID,
                name = NAME,
            )

        justRun {
            userAccessAuthorization.authorize(USER_ID)
        }

        every {
            updateUserInputPort.execute(
                userId = USER_ID,
                name = request.name,
                email = request.email,
                login = request.login,
                password = request.password,
                phone = request.phone,
                address = request.address,
                cpf = request.cpf,
                rg = request.rg,
                birthDate = request.birthDate,
            )
        } returns user

        val response = controller.updateUser(USER_ID, request)

        assertEquals(OK, response.statusCode)
        assertNotNull(response.body)

        verify(exactly = 1) {
            userAccessAuthorization.authorize(USER_ID)

            updateUserInputPort.execute(
                userId = USER_ID,
                name = request.name,
                email = request.email,
                login = request.login,
                password = request.password,
                phone = request.phone,
                address = request.address,
                cpf = request.cpf,
                rg = request.rg,
                birthDate = request.birthDate,
            )
        }
    }

    @Test
    fun `should reject updating unauthorized user`() {
        val request = buildUpdateUserRequest(name = NAME)

        every {
            userAccessAuthorization.authorize(USER_ID)
        } throws AccessDeniedException(ACCESS_DENIED)

        assertThrows(AccessDeniedException::class.java) {
            controller.updateUser(USER_ID, request)
        }

        verify(exactly = 1) {
            userAccessAuthorization.authorize(USER_ID)
        }

        verify {
            updateUserInputPort wasNot Called
        }
    }

    @Test
    fun `should delete user successfully`() {
        justRun {
            userAccessAuthorization.authorize(USER_ID)
        }

        justRun {
            deleteUserInputPort.execute(USER_ID)
        }

        controller.deleteUser(USER_ID)

        verify(exactly = 1) {
            userAccessAuthorization.authorize(USER_ID)
            deleteUserInputPort.execute(USER_ID)
        }
    }

    @Test
    fun `should reject deleting unauthorized user`() {
        every {
            userAccessAuthorization.authorize(USER_ID)
        } throws AccessDeniedException(ACCESS_DENIED)

        assertThrows(AccessDeniedException::class.java) {
            controller.deleteUser(USER_ID)
        }

        verify(exactly = 1) {
            userAccessAuthorization.authorize(USER_ID)
        }

        verify {
            deleteUserInputPort wasNot Called
        }
    }

    @Test
    fun `should update user access successfully`() {
        val request =
            buildUpdateUserAccessRequest(
                role = ROLE,
                status = STATUS,
            )

        val user =
            buildUser(
                userId = USER_ID,
                role = ROLE,
                status = STATUS,
            )

        every {
            updateUserAccessInputPort.execute(
                userId = USER_ID,
                role = request.role,
                status = request.status,
            )
        } returns user

        val response = controller.updateUserAccess(USER_ID, request)

        assertEquals(OK, response.statusCode)
        assertNotNull(response.body)

        verify(exactly = 1) {
            updateUserAccessInputPort.execute(
                userId = USER_ID,
                role = request.role,
                status = request.status,
            )
        }
    }

    companion object {
        private val USER_ID = UUID.randomUUID()

        private const val NAME = "Diogo Ferreira"
        private const val ACCESS_DENIED = "Access denied"

        private const val PAGE = 0
        private const val SIZE = 10
        private const val TOTAL_ELEMENTS = 1L
        private const val TOTAL_PAGES = 1

        private val ROLE = UserRole.CANDIDATE
        private val STATUS = UserStatus.ACTIVE
    }
}
