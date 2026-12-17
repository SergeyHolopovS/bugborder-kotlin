package com.sergeyholopov.bugborder.user.application.usecase.deleteuser

import java.util.UUID

data class DeleteUserResult(
    val deletedUserId: UUID,
)
