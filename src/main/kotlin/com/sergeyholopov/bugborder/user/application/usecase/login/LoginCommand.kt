package com.sergeyholopov.bugborder.user.application.usecase.login

data class LoginCommand(
    val email: String,
    val password: String,
)
