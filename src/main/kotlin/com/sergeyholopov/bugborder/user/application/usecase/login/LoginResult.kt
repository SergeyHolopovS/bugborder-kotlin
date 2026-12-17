package com.sergeyholopov.bugborder.user.application.usecase.login

import java.time.Instant

data class LoginResult(
    val accessToken: String,
    val refreshToken: String,
    val accessTokenExpiresAt: Instant,
    val refreshTokenExpiresAt: Instant,
    val tokenType: String,
)
