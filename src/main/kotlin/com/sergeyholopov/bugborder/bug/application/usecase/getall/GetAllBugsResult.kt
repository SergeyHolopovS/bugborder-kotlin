package com.sergeyholopov.bugborder.bug.application.usecase.getall

import com.sergeyholopov.bugborder.bug.domain.model.Bug

data class GetAllBugsResult(
    val content: List<Bug>,
    val page: Int,
    val size: Int,
    val totalElements: Long,
    val totalPages: Int,
    val first: Boolean,
    val last: Boolean,
)
