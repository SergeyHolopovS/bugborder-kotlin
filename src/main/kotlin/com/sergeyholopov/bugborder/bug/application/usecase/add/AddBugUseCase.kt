package com.sergeyholopov.bugborder.bug.application.usecase.add

import com.sergeyholopov.bugborder.bug.domain.repository.BugRepository
import com.sergeyholopov.bugborder.share.exceptions.ValidationException
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class AddBugUseCase(
    private val bugRepository: BugRepository,
) {

    @Transactional
    fun execute(command: AddBugCommand): AddBugResult {
        val name = command.name.trim()
        val description = command.description.trim()
        val tags = command.tags.map(String::trim).filter(String::isNotEmpty).distinct()

        if (name.isBlank()) throw ValidationException("Bug name must not be blank")
        if (description.isBlank()) throw ValidationException("Bug description must not be blank")

        return AddBugResult(
            bug = bugRepository.create(
                name = name,
                description = description,
                tags = tags,
                strength = command.strength,
                type = command.type,
            ),
        )
    }
}
