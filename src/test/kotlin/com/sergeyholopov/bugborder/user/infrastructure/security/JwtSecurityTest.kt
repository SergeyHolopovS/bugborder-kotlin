package com.sergeyholopov.bugborder.user.infrastructure.security

import jakarta.servlet.http.Cookie
import org.springframework.mock.web.MockHttpServletRequest
import org.springframework.mock.web.MockHttpServletResponse
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.core.userdetails.User
import org.springframework.security.core.userdetails.UserDetailsService
import tools.jackson.databind.ObjectMapper
import java.time.Duration
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class JwtSecurityTest {
    private val userDetails = User(
        "admin@example.com",
        "hash",
        listOf(SimpleGrantedAuthority("ROLE_ADMIN")),
    )
    private val jwtUtil = JwtUtil(
        properties = JwtProperties(
            secret = "test-secret-that-is-definitely-at-least-32-bytes",
            accessTokenTtl = Duration.ofMinutes(5),
            refreshTokenTtl = Duration.ofDays(1),
        ),
        objectMapper = ObjectMapper(),
        userDetailsService = UserDetailsService { userDetails },
    )

    @Test
    fun `access token contains authenticated subject`() {
        val token = jwtUtil.issueAccessToken(userDetails)

        assertEquals("admin@example.com", jwtUtil.extractSubjectFromAccessToken(token))
    }

    @Test
    fun `refresh token cannot be used as access token`() {
        val refreshToken = jwtUtil.issueRefreshToken(userDetails)

        assertFailsWith<JwtValidationException> {
            jwtUtil.extractSubjectFromAccessToken(refreshToken)
        }
    }

    @Test
    fun `refresh rotates both tokens`() {
        val original = jwtUtil.issueTokenPair(userDetails)
        val rotated = jwtUtil.refreshTokens(original.refreshToken)

        assertNotEquals(original.accessToken, rotated.accessToken)
        assertNotEquals(original.refreshToken, rotated.refreshToken)
    }

    @Test
    fun `tampered token is rejected`() {
        val token = jwtUtil.issueAccessToken(userDetails)
        val tampered = token.dropLast(1) + if (token.last() == 'a') "b" else "a"

        assertFailsWith<JwtValidationException> {
            jwtUtil.extractSubjectFromAccessToken(tampered)
        }
    }

    @Test
    fun `cookie service writes reads and clears http only tokens`() {
        val service = JwtCookieService(JwtCookieProperties())
        val tokens = jwtUtil.issueTokenPair(userDetails)
        val response = MockHttpServletResponse()

        service.writeTokens(
            response,
            tokens.accessToken,
            tokens.refreshToken,
            tokens.accessTokenExpiresAt,
            tokens.refreshTokenExpiresAt,
        )

        val setCookieHeaders = response.getHeaders("Set-Cookie")
        assertEquals(2, setCookieHeaders.size)
        assertTrue(setCookieHeaders.all { it.contains("HttpOnly") && it.contains("SameSite=Strict") })

        val request = MockHttpServletRequest().apply {
            setCookies(
                Cookie("access_token", tokens.accessToken),
                Cookie("refresh_token", tokens.refreshToken),
            )
        }
        assertEquals(tokens.accessToken, service.readAccessToken(request))
        assertEquals(tokens.refreshToken, service.readRefreshToken(request))

        val logoutResponse = MockHttpServletResponse()
        service.clearTokens(logoutResponse)
        assertTrue(logoutResponse.getHeaders("Set-Cookie").all { it.contains("Max-Age=0") })
    }
}
