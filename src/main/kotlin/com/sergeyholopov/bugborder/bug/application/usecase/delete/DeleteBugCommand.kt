package com.sergeyholopov.bugborder.bug.application.usecase.delete

import java.util.UUID

data class DeleteBugCommand(
    val id: UUID,
)
