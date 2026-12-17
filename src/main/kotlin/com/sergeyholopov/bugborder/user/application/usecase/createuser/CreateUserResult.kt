package com.sergeyholopov.bugborder.user.application.usecase.createuser

import com.sergeyholopov.bugborder.user.domain.model.UserType
import java.time.Instant
import java.util.UUID

data class CreateUserResult(
    val id: UUID,
    val email: String,
    val name: String,
    val type: UserType,
    val createdAt: Instant,
)
