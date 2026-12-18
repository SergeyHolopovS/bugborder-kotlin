package com.sergeyholopov.bugborder.user.infrastructure.persistence.repository

import com.sergeyholopov.bugborder.user.domain.model.User
import com.sergeyholopov.bugborder.user.domain.model.UserType
import com.sergeyholopov.bugborder.user.domain.repository.UserRepository
import com.sergeyholopov.bugborder.user.infrastructure.persistence.entity.UserJpaEntity
import com.sergeyholopov.bugborder.share.exceptions.UserAlreadyExistsException
import com.sergeyholopov.bugborder.share.exceptions.UserNotFoundException
import org.springframework.dao.DataIntegrityViolationException
import org.springframework.stereotype.Repository
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

@Repository
class UserRepositoryImpl(
    private val userJpaRepository: UserJpaRepository,
) : UserRepository {

    @Transactional(readOnly = true)
    override fun findByEmail(email: String): User =
        userJpaRepository.findByEmail(email)?.toDomain() ?: throw userNotFound(email)

    @Transactional(readOnly = true)
    override fun existsByEmail(email: String): Boolean = userJpaRepository.existsByEmail(email)

    @Transactional(readOnly = true)
    override fun existsByType(type: UserType): Boolean = userJpaRepository.existsByType(type)

    @Transactional
    override fun create(user: User): User = try {
        userJpaRepository.save(user.toEntity()).toDomain()
    } catch (exception: DataIntegrityViolationException) {
        throw UserAlreadyExistsException(user.email, exception)
    }

    @Transactional
    override fun delete(id: UUID) {
        if (!userJpaRepository.existsById(id)) {
            throw userNotFound(id)
        }
        userJpaRepository.deleteById(id)
    }

    private fun userNotFound(value: Any) = UserNotFoundException(value)
}

private fun User.toEntity(): UserJpaEntity = UserJpaEntity(
    id = id,
    email = email,
    name = name,
    passwordHash = passwordHash,
    type = type,
    createdAt = createdAt,
)

private fun UserJpaEntity.toDomain(): User = User(
    id = id,
    email = email,
    name = name,
    passwordHash = passwordHash,
    type = type,
    createdAt = createdAt,
)
