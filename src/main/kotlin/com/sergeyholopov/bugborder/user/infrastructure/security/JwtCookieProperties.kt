package com.sergeyholopov.bugborder.user.infrastructure.security

import org.springframework.boot.context.properties.ConfigurationProperties

@ConfigurationProperties("security.jwt.cookie")
data class JwtCookieProperties(
    val accessTokenName: String = "access_token",
    val refreshTokenName: String = "refresh_token",
    val secure: Boolean = false,
    val sameSite: String = "Strict",
)
