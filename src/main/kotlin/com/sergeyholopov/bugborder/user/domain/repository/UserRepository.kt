package com.sergeyholopov.bugborder.user.domain.repository

import com.sergeyholopov.bugborder.user.domain.model.User
import java.util.UUID

interface UserRepository {

    fun findByEmail(email: String): User

    fun existsByEmail(email: String): Boolean

    fun create(user: User): User

    fun delete(id: UUID)

}
