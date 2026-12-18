package com.sergeyholopov.bugborder.user.infrastructure.persistence.repository

import com.sergeyholopov.bugborder.user.infrastructure.persistence.entity.UserJpaEntity
import com.sergeyholopov.bugborder.user.domain.model.UserType
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface UserJpaRepository : JpaRepository<UserJpaEntity, UUID> {

    fun findByEmail(email: String): UserJpaEntity?

    fun existsByEmail(email: String): Boolean

    fun existsByType(type: UserType): Boolean
}
