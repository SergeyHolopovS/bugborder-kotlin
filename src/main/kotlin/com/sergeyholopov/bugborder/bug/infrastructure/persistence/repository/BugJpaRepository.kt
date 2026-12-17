package com.sergeyholopov.bugborder.bug.infrastructure.persistence.repository

import com.sergeyholopov.bugborder.bug.infrastructure.persistence.entity.BugJpaEntity
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface BugJpaRepository : JpaRepository<BugJpaEntity, UUID>
