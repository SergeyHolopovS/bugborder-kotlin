package com.sergeyholopov.bugborder.bug.application.usecase.getall

data class GetAllBugsCommand(
    val page: Int = 0,
    val size: Int = 20,
)
