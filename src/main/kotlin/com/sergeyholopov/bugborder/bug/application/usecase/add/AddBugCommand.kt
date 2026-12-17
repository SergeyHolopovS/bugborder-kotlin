package com.sergeyholopov.bugborder.bug.application.usecase.add

data class AddBugCommand(
    val name: String,
    val description: String,
    val tags: List<String> = emptyList(),
)
