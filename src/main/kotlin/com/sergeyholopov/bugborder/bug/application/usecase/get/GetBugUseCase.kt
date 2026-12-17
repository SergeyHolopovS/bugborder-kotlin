package com.sergeyholopov.bugborder.bug.application.usecase.get

import com.sergeyholopov.bugborder.bug.domain.repository.BugRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class GetBugUseCase(
    private val bugRepository: BugRepository,
) {

    @Transactional(readOnly = true)
    fun execute(command: GetBugCommand): GetBugResult =
        GetBugResult(bugRepository.get(command.id))
}
