package com.sergeyholopov.bugborder.bug.infrastructure.persistence.entity

import com.sergeyholopov.bugborder.bug.domain.model.Status
import com.sergeyholopov.bugborder.bug.domain.model.Strength
import com.sergeyholopov.bugborder.bug.domain.model.Type
import jakarta.persistence.CollectionTable
import jakarta.persistence.Column
import jakarta.persistence.ElementCollection
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.FetchType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.Table
import java.util.UUID

@Entity
@Table(name = "bugs")
open class BugJpaEntity(
    @field:Id
    open var id: UUID,

    @field:Column(nullable = false)
    open var name: String,

    @field:Column(nullable = false, columnDefinition = "TEXT")
    open var description: String,

    @field:ElementCollection(fetch = FetchType.LAZY)
    @field:CollectionTable(
        name = "bug_tags",
        joinColumns = [JoinColumn(name = "bug_id")],
    )
    @field:Column(name = "tag", nullable = false)
    open var tags: List<String>,

    @field:Enumerated(EnumType.STRING)
    @field:Column(nullable = false)
    open var status: Status,

    @field:Enumerated(EnumType.STRING)
    @field:Column(nullable = false)
    open var strength: Strength,

    @field:Enumerated(EnumType.STRING)
    @field:Column(name = "bug_type", nullable = false)
    open var type: Type,
)
