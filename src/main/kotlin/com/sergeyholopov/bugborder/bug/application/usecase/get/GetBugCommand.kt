package com.sergeyholopov.bugborder.bug.application.usecase.get

import java.util.UUID

data class GetBugCommand(
    val id: UUID,
)
