package com.sergeyholopov.bugborder.user.application

import com.sergeyholopov.bugborder.share.exceptions.InvalidCredentialsException
import com.sergeyholopov.bugborder.share.exceptions.UserAlreadyExistsException
import com.sergeyholopov.bugborder.share.exceptions.UserNotFoundException
import com.sergeyholopov.bugborder.support.InMemoryUserRepository
import com.sergeyholopov.bugborder.support.TestPasswordEncoder
import com.sergeyholopov.bugborder.user.application.usecase.createuser.CreateUserCommand
import com.sergeyholopov.bugborder.user.application.usecase.createuser.CreateUserUseCase
import com.sergeyholopov.bugborder.user.application.usecase.deleteuser.DeleteUserCommand
import com.sergeyholopov.bugborder.user.application.usecase.deleteuser.DeleteUserUseCase
import com.sergeyholopov.bugborder.user.application.usecase.login.LoginCommand
import com.sergeyholopov.bugborder.user.application.usecase.login.LoginUseCase
import com.sergeyholopov.bugborder.user.domain.model.UserType
import com.sergeyholopov.bugborder.user.infrastructure.security.JwtProperties
import com.sergeyholopov.bugborder.user.infrastructure.security.JwtUtil
import org.springframework.security.authentication.AuthenticationManager
import org.springframework.security.authentication.BadCredentialsException
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.core.userdetails.User
import org.springframework.security.core.userdetails.UserDetailsService
import tools.jackson.databind.ObjectMapper
import java.time.Duration
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class UserUseCasesTest {
    private val repository = InMemoryUserRepository()
    private val create = CreateUserUseCase(repository, TestPasswordEncoder())
    private val delete = DeleteUserUseCase(repository)

    @Test
    fun `admin can create a user with any role and encoded password`() {
        val result = create.execute(
            CreateUserCommand(
                email = "  Resolver@Example.com ",
                name = " Resolver ",
                password = "secret",
                type = UserType.RESOLVER,
            ),
        )

        val saved = repository.findByEmail("resolver@example.com")
        assertEquals(UserType.RESOLVER, result.type)
        assertEquals("Resolver", result.name)
        assertEquals("encoded:secret", saved.passwordHash)
    }

    @Test
    fun `create rejects duplicate email`() {
        val command = CreateUserCommand("user@example.com", "User", "secret", UserType.TESTER)
        create.execute(command)

        assertFailsWith<UserAlreadyExistsException> { create.execute(command) }
    }

    @Test
    fun `delete removes existing user and reports missing user`() {
        val created = create.execute(
            CreateUserCommand("user@example.com", "User", "secret", UserType.TESTER),
        )

        assertEquals(created.id, delete.execute(DeleteUserCommand(created.id)).deletedUserId)
        assertFailsWith<UserNotFoundException> { delete.execute(DeleteUserCommand(created.id)) }
    }

    @Test
    fun `login authenticates normalized email and returns token pair`() {
        val details = User(
            "user@example.com",
            "encoded:secret",
            listOf(SimpleGrantedAuthority("ROLE_TESTER")),
        )
        val authenticationManager = AuthenticationManager { authentication ->
            assertEquals("user@example.com", authentication.name)
            UsernamePasswordAuthenticationToken.authenticated(details, null, details.authorities)
        }
        val jwtUtil = jwtUtil(UserDetailsService { details })

        val result = LoginUseCase(authenticationManager, jwtUtil).execute(
            LoginCommand(" USER@EXAMPLE.COM ", "secret"),
        )

        assertTrue(result.accessToken.isNotBlank())
        assertTrue(result.refreshToken.isNotBlank())
        assertEquals("user@example.com", jwtUtil.extractSubjectFromAccessToken(result.accessToken))
    }

    @Test
    fun `login converts security failure to application exception`() {
        val manager = AuthenticationManager { throw BadCredentialsException("bad credentials") }
        val detailsService = UserDetailsService { throw AssertionError("must not load user") }

        assertFailsWith<InvalidCredentialsException> {
            LoginUseCase(manager, jwtUtil(detailsService)).execute(LoginCommand("user@example.com", "wrong"))
        }
    }

    private fun jwtUtil(userDetailsService: UserDetailsService) = JwtUtil(
        properties = JwtProperties(
            secret = "test-secret-that-is-definitely-at-least-32-bytes",
            accessTokenTtl = Duration.ofMinutes(5),
            refreshTokenTtl = Duration.ofDays(1),
        ),
        objectMapper = ObjectMapper(),
        userDetailsService = userDetailsService,
    )
}
