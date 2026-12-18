package com.sergeyholopov.bugborder.bug.presentation.controller

import com.sergeyholopov.bugborder.bug.application.usecase.add.AddBugCommand
import com.sergeyholopov.bugborder.bug.application.usecase.add.AddBugResult
import com.sergeyholopov.bugborder.bug.application.usecase.add.AddBugUseCase
import com.sergeyholopov.bugborder.bug.application.usecase.claim.ClaimBugCommand
import com.sergeyholopov.bugborder.bug.application.usecase.claim.ClaimBugResult
import com.sergeyholopov.bugborder.bug.application.usecase.claim.ClaimBugUseCase
import com.sergeyholopov.bugborder.bug.application.usecase.complete.CompleteBugCommand
import com.sergeyholopov.bugborder.bug.application.usecase.complete.CompleteBugResult
import com.sergeyholopov.bugborder.bug.application.usecase.complete.CompleteBugUseCase
import com.sergeyholopov.bugborder.bug.application.usecase.delete.DeleteBugCommand
import com.sergeyholopov.bugborder.bug.application.usecase.delete.DeleteBugResult
import com.sergeyholopov.bugborder.bug.application.usecase.delete.DeleteBugUseCase
import com.sergeyholopov.bugborder.bug.application.usecase.get.GetBugCommand
import com.sergeyholopov.bugborder.bug.application.usecase.get.GetBugResult
import com.sergeyholopov.bugborder.bug.application.usecase.get.GetBugUseCase
import com.sergeyholopov.bugborder.bug.application.usecase.getall.GetAllBugsCommand
import com.sergeyholopov.bugborder.bug.application.usecase.getall.GetAllBugsResult
import com.sergeyholopov.bugborder.bug.application.usecase.getall.GetAllBugsUseCase
import com.sergeyholopov.bugborder.share.config.OpenApiConfig
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import java.util.UUID

@RestController
@RequestMapping("/api/bugs")
@Tag(name = "Bugs")
@SecurityRequirement(name = OpenApiConfig.COOKIE_SECURITY_SCHEME)
class BugController(
    private val addBugUseCase: AddBugUseCase,
    private val claimBugUseCase: ClaimBugUseCase,
    private val completeBugUseCase: CompleteBugUseCase,
    private val deleteBugUseCase: DeleteBugUseCase,
    private val getBugUseCase: GetBugUseCase,
    private val getAllBugsUseCase: GetAllBugsUseCase,
) {

    @PostMapping
    @PreAuthorize("hasAnyRole('TESTER', 'ADMIN')")
    fun add(@RequestBody command: AddBugCommand): ResponseEntity<AddBugResult> =
        ResponseEntity.status(HttpStatus.CREATED).body(addBugUseCase.execute(command))

    @PostMapping("/{id}/claim")
    @PreAuthorize("hasAnyRole('RESOLVER', 'ADMIN')")
    fun claim(@PathVariable id: UUID): ClaimBugResult =
        claimBugUseCase.execute(ClaimBugCommand(id))

    @PostMapping("/{id}/complete")
    @PreAuthorize("hasAnyRole('RESOLVER', 'ADMIN')")
    fun complete(@PathVariable id: UUID): CompleteBugResult =
        completeBugUseCase.execute(CompleteBugCommand(id))

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    fun delete(@PathVariable id: UUID): DeleteBugResult =
        deleteBugUseCase.execute(DeleteBugCommand(id))

    @GetMapping("/{id}")
    fun get(@PathVariable id: UUID): GetBugResult =
        getBugUseCase.execute(GetBugCommand(id))

    @GetMapping
    fun getAll(
        @RequestParam(defaultValue = "0") page: Int,
        @RequestParam(defaultValue = "20") size: Int,
    ): GetAllBugsResult = getAllBugsUseCase.execute(GetAllBugsCommand(page, size))
}
