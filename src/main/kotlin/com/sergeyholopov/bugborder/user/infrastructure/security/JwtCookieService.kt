package com.sergeyholopov.bugborder.user.infrastructure.security

import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.http.HttpHeaders
import org.springframework.http.ResponseCookie
import org.springframework.stereotype.Component
import java.time.Duration
import java.time.Instant

@Component
class JwtCookieService(
    private val properties: JwtCookieProperties,
) {

    fun writeTokens(
        response: HttpServletResponse,
        accessToken: String,
        refreshToken: String,
        accessTokenExpiresAt: Instant,
        refreshTokenExpiresAt: Instant,
    ) {
        response.addHeader(
            HttpHeaders.SET_COOKIE,
            cookie(
                name = properties.accessTokenName,
                value = accessToken,
                path = "/",
                expiresAt = accessTokenExpiresAt,
            ).toString(),
        )
        response.addHeader(
            HttpHeaders.SET_COOKIE,
            cookie(
                name = properties.refreshTokenName,
                value = refreshToken,
                path = AUTH_PATH,
                expiresAt = refreshTokenExpiresAt,
            ).toString(),
        )
    }

    fun readAccessToken(request: HttpServletRequest): String? =
        request.cookies?.firstOrNull { it.name == properties.accessTokenName }?.value

    fun readRefreshToken(request: HttpServletRequest): String? =
        request.cookies?.firstOrNull { it.name == properties.refreshTokenName }?.value

    fun clearTokens(response: HttpServletResponse) {
        response.addHeader(
            HttpHeaders.SET_COOKIE,
            expiredCookie(properties.accessTokenName, "/").toString(),
        )
        response.addHeader(
            HttpHeaders.SET_COOKIE,
            expiredCookie(properties.refreshTokenName, AUTH_PATH).toString(),
        )
    }

    private fun cookie(
        name: String,
        value: String,
        path: String,
        expiresAt: Instant,
    ): ResponseCookie = baseCookie(name, value, path)
        .maxAge(Duration.ofSeconds(maxOf(0, Duration.between(Instant.now(), expiresAt).seconds)))
        .build()

    private fun expiredCookie(name: String, path: String): ResponseCookie =
        baseCookie(name, "", path).maxAge(Duration.ZERO).build()

    private fun baseCookie(name: String, value: String, path: String): ResponseCookie.ResponseCookieBuilder =
        ResponseCookie.from(name, value)
            .httpOnly(true)
            .secure(properties.secure)
            .sameSite(properties.sameSite)
            .path(path)

    private companion object {
        const val AUTH_PATH = "/api/auth"
    }
}
