package com.sergeyholopov.bugborder.support

import com.sergeyholopov.bugborder.bug.domain.model.Bug
import com.sergeyholopov.bugborder.bug.domain.model.BugPage
import com.sergeyholopov.bugborder.bug.domain.model.Status
import com.sergeyholopov.bugborder.bug.domain.model.Strength
import com.sergeyholopov.bugborder.bug.domain.model.Type
import com.sergeyholopov.bugborder.bug.domain.repository.BugRepository
import com.sergeyholopov.bugborder.share.exceptions.BugNotFoundException
import com.sergeyholopov.bugborder.share.exceptions.UserNotFoundException
import com.sergeyholopov.bugborder.user.domain.model.User
import com.sergeyholopov.bugborder.user.domain.model.UserType
import com.sergeyholopov.bugborder.user.domain.repository.UserRepository
import java.util.UUID

class InMemoryBugRepository : BugRepository {
    val bugs = linkedMapOf<UUID, Bug>()

    override fun create(
        name: String,
        description: String,
        tags: List<String>,
        strength: Strength,
        type: Type,
    ): Bug = Bug(
        id = UUID.randomUUID(),
        name = name,
        description = description,
        tags = tags,
        status = Status.OPEN,
        strength = strength,
        type = type,
    ).also { bugs[it.id] = it }

    override fun getById(id: String): Bug = get(UUID.fromString(id))

    override fun list(): List<Bug> = bugs.values.toList()

    override fun list(page: Int, size: Int): BugPage {
        val all = list()
        val from = (page * size).coerceAtMost(all.size)
        val to = (from + size).coerceAtMost(all.size)
        val totalPages = if (all.isEmpty()) 0 else (all.size + size - 1) / size
        return BugPage(
            content = all.subList(from, to),
            page = page,
            size = size,
            totalElements = all.size.toLong(),
            totalPages = totalPages,
            first = page == 0,
            last = page >= totalPages - 1,
        )
    }

    override fun get(id: UUID): Bug = bugs[id] ?: throw BugNotFoundException(id)

    override fun claim(id: UUID): Bug = updateStatus(id, Status.IN_PROGRESS)

    override fun complete(id: UUID): Bug = updateStatus(id, Status.COMPLETED)

    override fun delete(id: UUID) {
        if (bugs.remove(id) == null) throw BugNotFoundException(id)
    }

    private fun updateStatus(id: UUID, status: Status): Bug =
        get(id).copy(status = status).also { bugs[id] = it }
}

class InMemoryUserRepository : UserRepository {
    val users = linkedMapOf<UUID, User>()

    override fun findByEmail(email: String): User =
        users.values.firstOrNull { it.email == email } ?: throw UserNotFoundException(email)

    override fun existsByEmail(email: String): Boolean = users.values.any { it.email == email }

    override fun existsByType(type: UserType): Boolean = users.values.any { it.type == type }

    override fun create(user: User): User = user.also { users[it.id] = it }

    override fun delete(id: UUID) {
        if (users.remove(id) == null) throw UserNotFoundException(id)
    }
}
