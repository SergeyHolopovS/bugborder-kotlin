package com.sergeyholopov.bugborder.user.presentation.controller

import com.sergeyholopov.bugborder.user.application.usecase.createuser.CreateUserCommand
import com.sergeyholopov.bugborder.user.application.usecase.createuser.CreateUserResult
import com.sergeyholopov.bugborder.user.application.usecase.createuser.CreateUserUseCase
import com.sergeyholopov.bugborder.user.application.usecase.deleteuser.DeleteUserCommand
import com.sergeyholopov.bugborder.user.application.usecase.deleteuser.DeleteUserResult
import com.sergeyholopov.bugborder.user.application.usecase.deleteuser.DeleteUserUseCase
import com.sergeyholopov.bugborder.user.application.usecase.login.LoginCommand
import com.sergeyholopov.bugborder.user.application.usecase.login.LoginResult
import com.sergeyholopov.bugborder.user.application.usecase.login.LoginUseCase
import com.sergeyholopov.bugborder.user.application.usecase.registration.RegistrationCommand
import com.sergeyholopov.bugborder.user.application.usecase.registration.RegistrationResult
import com.sergeyholopov.bugborder.user.application.usecase.registration.RegistrationUseCase
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.util.UUID

@RestController
@RequestMapping("/api")
class UserController(
    private val registrationUseCase: RegistrationUseCase,
    private val loginUseCase: LoginUseCase,
    private val createUserUseCase: CreateUserUseCase,
    private val deleteUserUseCase: DeleteUserUseCase,
) {

    @PostMapping("/auth/registration")
    fun registration(@RequestBody command: RegistrationCommand): ResponseEntity<RegistrationResult> =
        ResponseEntity.status(HttpStatus.CREATED).body(registrationUseCase.execute(command))

    @PostMapping("/auth/login")
    fun login(@RequestBody command: LoginCommand): LoginResult = loginUseCase.execute(command)

    @PostMapping("/users")
    @PreAuthorize("hasRole('ADMIN')")
    fun createUser(@RequestBody command: CreateUserCommand): ResponseEntity<CreateUserResult> =
        ResponseEntity.status(HttpStatus.CREATED).body(createUserUseCase.execute(command))

    @DeleteMapping("/users/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    fun deleteUser(@PathVariable id: UUID): DeleteUserResult =
        deleteUserUseCase.execute(DeleteUserCommand(id))
}
