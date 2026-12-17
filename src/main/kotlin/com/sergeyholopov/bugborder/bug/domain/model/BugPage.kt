package com.sergeyholopov.bugborder.bug.domain.model

data class BugPage(
    val content: List<Bug>,
    val page: Int,
    val size: Int,
    val totalElements: Long,
    val totalPages: Int,
    val first: Boolean,
    val last: Boolean,
)
