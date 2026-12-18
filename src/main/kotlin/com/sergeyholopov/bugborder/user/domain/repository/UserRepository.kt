package com.sergeyholopov.bugborder.user.domain.repository

import com.sergeyholopov.bugborder.user.domain.model.User
import com.sergeyholopov.bugborder.user.domain.model.UserType
import java.util.UUID

interface UserRepository {

    fun findByEmail(email: String): User

    fun existsByEmail(email: String): Boolean

    fun existsByType(type: UserType): Boolean

    fun create(user: User): User

    fun delete(id: UUID)

}
