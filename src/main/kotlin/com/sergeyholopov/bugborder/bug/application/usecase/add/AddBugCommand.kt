package com.sergeyholopov.bugborder.bug.application.usecase.add

import com.sergeyholopov.bugborder.bug.domain.model.Strength
import com.sergeyholopov.bugborder.bug.domain.model.Type

data class AddBugCommand(
    val name: String,
    val description: String,
    val tags: List<String> = emptyList(),
    val strength: Strength,
    val type: Type,
)
