package com.sergeyholopov.bugborder.share.exceptions

import jakarta.servlet.http.HttpServletRequest
import org.slf4j.LoggerFactory
import org.springframework.dao.DataIntegrityViolationException
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.http.converter.HttpMessageNotReadableException
import org.springframework.security.access.AccessDeniedException
import org.springframework.security.core.AuthenticationException
import org.springframework.web.HttpRequestMethodNotSupportedException
import org.springframework.web.bind.MissingServletRequestParameterException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import org.springframework.web.method.annotation.HandlerMethodValidationException
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException
import org.springframework.web.servlet.NoHandlerFoundException
import org.springframework.web.servlet.resource.NoResourceFoundException
import java.time.Instant

@RestControllerAdvice
class GlobalExceptionHandler {

    @ExceptionHandler(BasicException::class)
    fun handleBasicException(
        exception: BasicException,
        request: HttpServletRequest,
    ): ResponseEntity<ApiErrorResponse> = response(
        status = exception.status,
        code = exception.code,
        message = exception.message ?: exception.status.reasonPhrase,
        request = request,
    )

    @ExceptionHandler(
        HttpMessageNotReadableException::class,
        MethodArgumentTypeMismatchException::class,
        MissingServletRequestParameterException::class,
        HandlerMethodValidationException::class,
    )
    fun handleBadRequest(
        exception: Exception,
        request: HttpServletRequest,
    ): ResponseEntity<ApiErrorResponse> = response(
        status = HttpStatus.BAD_REQUEST,
        code = "BAD_REQUEST",
        message = "Request is invalid or malformed",
        request = request,
    )

    @ExceptionHandler(AuthenticationException::class)
    fun handleAuthentication(
        exception: AuthenticationException,
        request: HttpServletRequest,
    ): ResponseEntity<ApiErrorResponse> = response(
        status = HttpStatus.UNAUTHORIZED,
        code = "UNAUTHORIZED",
        message = "Authentication is required",
        request = request,
    )

    @ExceptionHandler(AccessDeniedException::class)
    fun handleAccessDenied(
        exception: AccessDeniedException,
        request: HttpServletRequest,
    ): ResponseEntity<ApiErrorResponse> = response(
        status = HttpStatus.FORBIDDEN,
        code = "ACCESS_DENIED",
        message = "Access is denied",
        request = request,
    )

    @ExceptionHandler(DataIntegrityViolationException::class)
    fun handleDataIntegrity(
        exception: DataIntegrityViolationException,
        request: HttpServletRequest,
    ): ResponseEntity<ApiErrorResponse> = response(
        status = HttpStatus.CONFLICT,
        code = "DATA_CONFLICT",
        message = "The request conflicts with existing data",
        request = request,
    )

    @ExceptionHandler(NoResourceFoundException::class, NoHandlerFoundException::class)
    fun handleNotFound(
        exception: Exception,
        request: HttpServletRequest,
    ): ResponseEntity<ApiErrorResponse> = response(
        status = HttpStatus.NOT_FOUND,
        code = "RESOURCE_NOT_FOUND",
        message = "Requested resource was not found",
        request = request,
    )

    @ExceptionHandler(HttpRequestMethodNotSupportedException::class)
    fun handleMethodNotAllowed(
        exception: HttpRequestMethodNotSupportedException,
        request: HttpServletRequest,
    ): ResponseEntity<ApiErrorResponse> = response(
        status = HttpStatus.METHOD_NOT_ALLOWED,
        code = "METHOD_NOT_ALLOWED",
        message = "HTTP method is not supported for this resource",
        request = request,
    )

    @ExceptionHandler(Exception::class)
    fun handleUnexpected(
        exception: Exception,
        request: HttpServletRequest,
    ): ResponseEntity<ApiErrorResponse> {
        logger.error("Unhandled exception while processing ${request.method} ${request.requestURI}", exception)
        return response(
            status = HttpStatus.INTERNAL_SERVER_ERROR,
            code = "INTERNAL_ERROR",
            message = "An unexpected error occurred",
            request = request,
        )
    }

    private fun response(
        status: HttpStatus,
        code: String,
        message: String,
        request: HttpServletRequest,
    ): ResponseEntity<ApiErrorResponse> = ResponseEntity.status(status).body(
        ApiErrorResponse(
            timestamp = Instant.now(),
            status = status.value(),
            error = status.reasonPhrase,
            code = code,
            message = message,
            path = request.requestURI,
        ),
    )

    private companion object {
        val logger = LoggerFactory.getLogger(GlobalExceptionHandler::class.java)
    }
}

data class ApiErrorResponse(
    val timestamp: Instant,
    val status: Int,
    val error: String,
    val code: String,
    val message: String,
    val path: String,
)
