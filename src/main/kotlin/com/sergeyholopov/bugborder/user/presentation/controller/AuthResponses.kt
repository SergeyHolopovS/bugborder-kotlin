package com.sergeyholopov.bugborder.user.presentation.controller

import java.time.Instant

data class AuthenticationResponse(
    val accessTokenExpiresAt: Instant,
    val refreshTokenExpiresAt: Instant,
)

data class CsrfResponse(
    val headerName: String,
    val parameterName: String,
    val token: String,
)
