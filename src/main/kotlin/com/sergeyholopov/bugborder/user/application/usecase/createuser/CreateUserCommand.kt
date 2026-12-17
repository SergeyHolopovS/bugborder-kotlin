package com.sergeyholopov.bugborder.user.application.usecase.createuser

import com.sergeyholopov.bugborder.user.domain.model.UserType

data class CreateUserCommand(
    val email: String,
    val name: String,
    val password: String,
    val type: UserType,
)
