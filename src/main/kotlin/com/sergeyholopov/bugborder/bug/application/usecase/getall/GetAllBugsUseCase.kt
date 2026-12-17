package com.sergeyholopov.bugborder.bug.application.usecase.getall

import com.sergeyholopov.bugborder.bug.domain.repository.BugRepository
import com.sergeyholopov.bugborder.share.exceptions.ValidationException
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class GetAllBugsUseCase(
    private val bugRepository: BugRepository,
) {

    @Transactional(readOnly = true)
    fun execute(command: GetAllBugsCommand): GetAllBugsResult {
        if (command.page < 0) throw ValidationException("Page must not be negative")
        if (command.size !in 1..MAX_PAGE_SIZE) {
            throw ValidationException("Page size must be between 1 and $MAX_PAGE_SIZE")
        }

        val result = bugRepository.list(command.page, command.size)
        return GetAllBugsResult(
            content = result.content,
            page = result.page,
            size = result.size,
            totalElements = result.totalElements,
            totalPages = result.totalPages,
            first = result.first,
            last = result.last,
        )
    }

    private companion object {
        const val MAX_PAGE_SIZE = 100
    }
}
