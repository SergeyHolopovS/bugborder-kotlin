package com.sergeyholopov.bugborder.share.exceptions

import org.springframework.http.HttpStatus

open class BasicException(
    val status: HttpStatus,
    val code: String,
    message: String,
    cause: Throwable? = null,
) : RuntimeException(message, cause)
