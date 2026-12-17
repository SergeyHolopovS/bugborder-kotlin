package com.sergeyholopov.bugborder.user.application.usecase.deleteuser

import java.util.UUID

data class DeleteUserCommand(
    val id: UUID,
)
