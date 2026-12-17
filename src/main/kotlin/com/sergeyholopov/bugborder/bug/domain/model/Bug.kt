package com.sergeyholopov.bugborder.bug.domain.model

import java.util.UUID

data class Bug(
    val id: UUID,
    val name: String,
    val description: String,
    val tags: List<String>,
    val status: Status,
    val strength: Strength,
    val type: Type,
)
