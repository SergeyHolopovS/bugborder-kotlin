package com.sergeyholopov.bugborder.user.application.usecase.registration

data class RegistrationCommand(
    val email: String,
    val name: String,
    val password: String,
)
