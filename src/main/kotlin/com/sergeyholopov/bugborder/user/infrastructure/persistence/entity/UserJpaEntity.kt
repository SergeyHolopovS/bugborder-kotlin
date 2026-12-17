package com.sergeyholopov.bugborder.user.infrastructure.persistence.entity

import com.sergeyholopov.bugborder.user.domain.model.UserType
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.Instant
import java.util.UUID

@Entity
@Table(name = "users")
open class UserJpaEntity(
    @field:Id
    open var id: UUID,

    @field:Column(nullable = false, unique = true)
    open var email: String,

    @field:Column(nullable = false)
    open var name: String,

    @field:Column(name = "password_hash", nullable = false)
    open var passwordHash: String,

    @field:Enumerated(EnumType.STRING)
    @field:Column(name = "user_type", nullable = false)
    open var type: UserType,

    @field:Column(name = "created_at", nullable = false, updatable = false)
    open var createdAt: Instant,
)
