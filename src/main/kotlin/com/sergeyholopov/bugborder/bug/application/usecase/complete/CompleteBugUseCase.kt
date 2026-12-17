package com.sergeyholopov.bugborder.bug.application.usecase.complete

import com.sergeyholopov.bugborder.bug.domain.model.Status
import com.sergeyholopov.bugborder.bug.domain.repository.BugRepository
import com.sergeyholopov.bugborder.share.exceptions.InvalidBugStateException
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class CompleteBugUseCase(
    private val bugRepository: BugRepository,
) {

    @Transactional
    fun execute(command: CompleteBugCommand): CompleteBugResult {
        val bug = bugRepository.get(command.id)
        if (bug.status != Status.IN_PROGRESS) {
            throw InvalidBugStateException(bug.id, bug.status, "completed")
        }

        return CompleteBugResult(bugRepository.complete(command.id))
    }
}
