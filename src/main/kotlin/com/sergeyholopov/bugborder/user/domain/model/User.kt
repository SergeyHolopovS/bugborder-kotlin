package com.sergeyholopov.bugborder.user.domain.model

import java.time.Instant
import java.util.UUID

data class User(
    val id: UUID,
    val email: String,
    val name: String,
    val passwordHash: String,
    val type: UserType,
    val createdAt: Instant,
)
