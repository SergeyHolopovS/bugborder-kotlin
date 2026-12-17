package com.sergeyholopov.bugborder.share.exceptions

import org.springframework.http.HttpStatus
import com.sergeyholopov.bugborder.bug.domain.model.Status
import java.util.UUID

class ValidationException(message: String) : BasicException(
    status = HttpStatus.BAD_REQUEST,
    code = "VALIDATION_ERROR",
    message = message,
)

class InvalidIdentifierException(
    entity: String,
    identifier: String,
    cause: Throwable? = null,
) : BasicException(
    status = HttpStatus.BAD_REQUEST,
    code = "INVALID_IDENTIFIER",
    message = "Invalid $entity identifier: $identifier",
    cause = cause,
)

class InvalidCredentialsException(cause: Throwable? = null) : BasicException(
    status = HttpStatus.UNAUTHORIZED,
    code = "INVALID_CREDENTIALS",
    message = "Invalid email or password",
    cause = cause,
)

class UserNotFoundException(identifier: Any) : BasicException(
    status = HttpStatus.NOT_FOUND,
    code = "USER_NOT_FOUND",
    message = "User with identifier $identifier was not found",
)

class BugNotFoundException(identifier: Any) : BasicException(
    status = HttpStatus.NOT_FOUND,
    code = "BUG_NOT_FOUND",
    message = "Bug with identifier $identifier was not found",
)

class InvalidBugStateException(
    id: UUID,
    currentStatus: Status,
    action: String,
) : BasicException(
    status = HttpStatus.CONFLICT,
    code = "INVALID_BUG_STATE",
    message = "Bug $id cannot be $action while its status is $currentStatus",
)

class UserAlreadyExistsException(
    email: String,
    cause: Throwable? = null,
) : BasicException(
    status = HttpStatus.CONFLICT,
    code = "USER_ALREADY_EXISTS",
    message = "User with email $email already exists",
    cause = cause,
)

class PasswordEncodingException(cause: Throwable? = null) : BasicException(
    status = HttpStatus.INTERNAL_SERVER_ERROR,
    code = "PASSWORD_ENCODING_ERROR",
    message = "Unable to process password",
    cause = cause,
)
