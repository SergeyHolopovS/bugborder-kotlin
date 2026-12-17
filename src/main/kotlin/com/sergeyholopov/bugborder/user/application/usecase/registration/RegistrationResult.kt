package com.sergeyholopov.bugborder.user.application.usecase.registration

import com.sergeyholopov.bugborder.user.domain.model.UserType
import java.time.Instant
import java.util.UUID

data class RegistrationResult(
    val userId: UUID,
    val email: String,
    val name: String,
    val type: UserType,
    val accessToken: String,
    val refreshToken: String,
    val accessTokenExpiresAt: Instant,
    val refreshTokenExpiresAt: Instant,
    val tokenType: String,
)
