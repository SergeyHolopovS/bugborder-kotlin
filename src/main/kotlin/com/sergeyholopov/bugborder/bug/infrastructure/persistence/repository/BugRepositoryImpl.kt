package com.sergeyholopov.bugborder.bug.infrastructure.persistence.repository

import com.sergeyholopov.bugborder.bug.domain.model.Bug
import com.sergeyholopov.bugborder.bug.domain.model.BugPage
import com.sergeyholopov.bugborder.bug.domain.model.Status
import com.sergeyholopov.bugborder.bug.domain.model.Strength
import com.sergeyholopov.bugborder.bug.domain.model.Type
import com.sergeyholopov.bugborder.bug.domain.repository.BugRepository
import com.sergeyholopov.bugborder.bug.infrastructure.persistence.entity.BugJpaEntity
import com.sergeyholopov.bugborder.share.exceptions.BugNotFoundException
import com.sergeyholopov.bugborder.share.exceptions.InvalidIdentifierException
import org.springframework.data.repository.findByIdOrNull
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Sort
import org.springframework.stereotype.Repository
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

@Repository
class BugRepositoryImpl(
    private val bugJpaRepository: BugJpaRepository,
) : BugRepository {

    @Transactional
    override fun create(
        name: String,
        description: String,
        tags: List<String>,
        strength: Strength,
        type: Type,
    ): Bug {
        val entity = BugJpaEntity(
            id = UUID.randomUUID(),
            name = name,
            description = description,
            tags = tags.toList(),
            status = Status.OPEN,
            strength = strength,
            type = type,
        )

        return bugJpaRepository.save(entity).toDomain()
    }

    @Transactional(readOnly = true)
    override fun getById(id: String): Bug = try {
        get(UUID.fromString(id))
    } catch (exception: IllegalArgumentException) {
        throw InvalidIdentifierException("bug", id, exception)
    }

    @Transactional(readOnly = true)
    override fun list(): List<Bug> = bugJpaRepository.findAll().map { it.toDomain() }

    @Transactional(readOnly = true)
    override fun list(page: Int, size: Int): BugPage {
        val pageable = PageRequest.of(
            page,
            size,
            Sort.by(Sort.Order.asc("name"), Sort.Order.asc("id")),
        )
        val result = bugJpaRepository.findAll(pageable)

        return BugPage(
            content = result.content.map { it.toDomain() },
            page = result.number,
            size = result.size,
            totalElements = result.totalElements,
            totalPages = result.totalPages,
            first = result.isFirst,
            last = result.isLast,
        )
    }

    @Transactional(readOnly = true)
    override fun get(id: UUID): Bug = findEntity(id).toDomain()

    @Transactional
    override fun claim(id: UUID): Bug {
        val entity = findEntity(id)
        entity.status = Status.IN_PROGRESS

        return bugJpaRepository.save(entity).toDomain()
    }

    @Transactional
    override fun complete(id: UUID): Bug {
        val entity = findEntity(id)
        entity.status = Status.COMPLETED

        return bugJpaRepository.save(entity).toDomain()
    }

    @Transactional
    override fun delete(id: UUID) {
        if (!bugJpaRepository.existsById(id)) {
            throw bugNotFound(id)
        }
        bugJpaRepository.deleteById(id)
    }

    private fun findEntity(id: UUID): BugJpaEntity =
        bugJpaRepository.findByIdOrNull(id) ?: throw bugNotFound(id)

    private fun bugNotFound(id: UUID) = BugNotFoundException(id)
}

private fun BugJpaEntity.toDomain(): Bug = Bug(
    id = id,
    name = name,
    description = description,
    tags = tags.toList(),
    status = status,
    strength = strength,
    type = type,
)
