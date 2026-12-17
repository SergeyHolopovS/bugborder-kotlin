package com.sergeyholopov.bugborder.user.infrastructure.security

import java.time.Instant

data class JwtTokenPair(
    val accessToken: String,
    val refreshToken: String,
    val accessTokenExpiresAt: Instant,
    val refreshTokenExpiresAt: Instant,
    val tokenType: String = "Bearer",
)
