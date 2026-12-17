package com.sergeyholopov.bugborder.bug.application.usecase.delete

import java.util.UUID

data class DeleteBugResult(
    val deletedBugId: UUID,
)
