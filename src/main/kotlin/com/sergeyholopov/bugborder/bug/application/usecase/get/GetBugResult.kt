package com.sergeyholopov.bugborder.bug.application.usecase.get

import com.sergeyholopov.bugborder.bug.domain.model.Bug

data class GetBugResult(
    val bug: Bug,
)
