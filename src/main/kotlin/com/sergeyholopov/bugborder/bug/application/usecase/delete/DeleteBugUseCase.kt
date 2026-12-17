package com.sergeyholopov.bugborder.bug.application.usecase.delete

import com.sergeyholopov.bugborder.bug.domain.repository.BugRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class DeleteBugUseCase(
    private val bugRepository: BugRepository,
) {

    @Transactional
    fun execute(command: DeleteBugCommand): DeleteBugResult {
        bugRepository.delete(command.id)
        return DeleteBugResult(command.id)
    }
}
