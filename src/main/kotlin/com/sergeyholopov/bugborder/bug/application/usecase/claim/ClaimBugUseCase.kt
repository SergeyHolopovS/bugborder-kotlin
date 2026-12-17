package com.sergeyholopov.bugborder.bug.application.usecase.claim

import com.sergeyholopov.bugborder.bug.domain.model.Status
import com.sergeyholopov.bugborder.bug.domain.repository.BugRepository
import com.sergeyholopov.bugborder.share.exceptions.InvalidBugStateException
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class ClaimBugUseCase(
    private val bugRepository: BugRepository,
) {

    @Transactional
    fun execute(command: ClaimBugCommand): ClaimBugResult {
        val bug = bugRepository.get(command.id)
        if (bug.status != Status.OPEN) {
            throw InvalidBugStateException(bug.id, bug.status, "claimed")
        }

        return ClaimBugResult(bugRepository.claim(command.id))
    }
}
