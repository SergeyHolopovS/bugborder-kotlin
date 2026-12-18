package com.sergeyholopov.bugborder.bug.domain.repository

import com.sergeyholopov.bugborder.bug.domain.model.Bug
import com.sergeyholopov.bugborder.bug.domain.model.BugPage
import com.sergeyholopov.bugborder.bug.domain.model.Strength
import com.sergeyholopov.bugborder.bug.domain.model.Type
import java.util.UUID

interface BugRepository {

    fun create(
        name: String,
        description: String,
        tags: List<String>,
        strength: Strength,
        type: Type,
    ): Bug

    fun getById(id: String): Bug

    fun list(): List<Bug>

    fun list(page: Int, size: Int): BugPage

    fun get(id: UUID): Bug

    fun claim(id: UUID): Bug

    fun complete(id: UUID): Bug

    fun delete(id: UUID)
}
