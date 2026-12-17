package com.sergeyholopov.bugborder.user.application.usecase.deleteuser

import com.sergeyholopov.bugborder.user.domain.repository.UserRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class DeleteUserUseCase(
    private val userRepository: UserRepository,
) {

    @Transactional
    fun execute(command: DeleteUserCommand): DeleteUserResult {
        userRepository.delete(command.id)
        return DeleteUserResult(deletedUserId = command.id)
    }
}
