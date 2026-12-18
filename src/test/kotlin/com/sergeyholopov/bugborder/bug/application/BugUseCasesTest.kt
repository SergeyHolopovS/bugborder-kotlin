package com.sergeyholopov.bugborder.bug.application

import com.sergeyholopov.bugborder.bug.application.usecase.add.AddBugCommand
import com.sergeyholopov.bugborder.bug.application.usecase.add.AddBugUseCase
import com.sergeyholopov.bugborder.bug.application.usecase.claim.ClaimBugCommand
import com.sergeyholopov.bugborder.bug.application.usecase.claim.ClaimBugUseCase
import com.sergeyholopov.bugborder.bug.application.usecase.complete.CompleteBugCommand
import com.sergeyholopov.bugborder.bug.application.usecase.complete.CompleteBugUseCase
import com.sergeyholopov.bugborder.bug.application.usecase.delete.DeleteBugCommand
import com.sergeyholopov.bugborder.bug.application.usecase.delete.DeleteBugUseCase
import com.sergeyholopov.bugborder.bug.application.usecase.get.GetBugCommand
import com.sergeyholopov.bugborder.bug.application.usecase.get.GetBugUseCase
import com.sergeyholopov.bugborder.bug.application.usecase.getall.GetAllBugsCommand
import com.sergeyholopov.bugborder.bug.application.usecase.getall.GetAllBugsUseCase
import com.sergeyholopov.bugborder.bug.domain.model.Status
import com.sergeyholopov.bugborder.bug.domain.model.Strength
import com.sergeyholopov.bugborder.bug.domain.model.Type
import com.sergeyholopov.bugborder.share.exceptions.BugNotFoundException
import com.sergeyholopov.bugborder.share.exceptions.InvalidBugStateException
import com.sergeyholopov.bugborder.share.exceptions.ValidationException
import com.sergeyholopov.bugborder.support.InMemoryBugRepository
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class BugUseCasesTest {
    private val repository = InMemoryBugRepository()
    private val add = AddBugUseCase(repository)
    private val claim = ClaimBugUseCase(repository)
    private val complete = CompleteBugUseCase(repository)
    private val delete = DeleteBugUseCase(repository)
    private val get = GetBugUseCase(repository)
    private val getAll = GetAllBugsUseCase(repository)

    @Test
    fun `add normalizes input and preserves report classification`() {
        val result = add.execute(
            AddBugCommand(
                name = "  Broken login  ",
                description = "  Submit does nothing  ",
                tags = listOf(" auth ", "", "auth", "frontend"),
                strength = Strength.HIGH,
                type = Type.REST,
            ),
        )

        assertEquals("Broken login", result.bug.name)
        assertEquals("Submit does nothing", result.bug.description)
        assertEquals(listOf("auth", "frontend"), result.bug.tags)
        assertEquals(Status.OPEN, result.bug.status)
        assertEquals(Strength.HIGH, result.bug.strength)
        assertEquals(Type.REST, result.bug.type)
    }

    @Test
    fun `bug follows open claimed completed lifecycle`() {
        val created = createBug()

        val claimed = claim.execute(ClaimBugCommand(created.id)).bug
        val completed = complete.execute(CompleteBugCommand(created.id)).bug

        assertEquals(Status.IN_PROGRESS, claimed.status)
        assertEquals(Status.COMPLETED, completed.status)
    }

    @Test
    fun `invalid lifecycle transitions return domain conflict`() {
        val created = createBug()

        assertFailsWith<InvalidBugStateException> {
            complete.execute(CompleteBugCommand(created.id))
        }
        claim.execute(ClaimBugCommand(created.id))
        assertFailsWith<InvalidBugStateException> {
            claim.execute(ClaimBugCommand(created.id))
        }
    }

    @Test
    fun `get all paginates and validates boundaries`() {
        repeat(3) { createBug(name = "Bug $it") }

        val first = getAll.execute(GetAllBugsCommand(page = 0, size = 2))
        val second = getAll.execute(GetAllBugsCommand(page = 1, size = 2))

        assertEquals(2, first.content.size)
        assertEquals(3, first.totalElements)
        assertEquals(2, first.totalPages)
        assertEquals(1, second.content.size)
        assertFailsWith<ValidationException> { getAll.execute(GetAllBugsCommand(-1, 20)) }
        assertFailsWith<ValidationException> { getAll.execute(GetAllBugsCommand(0, 101)) }
    }

    @Test
    fun `get and delete delegate by identifier`() {
        val created = createBug()

        assertEquals(created, get.execute(GetBugCommand(created.id)).bug)
        assertEquals(created.id, delete.execute(DeleteBugCommand(created.id)).deletedBugId)
        assertFailsWith<BugNotFoundException> { get.execute(GetBugCommand(created.id)) }
    }

    @Test
    fun `add rejects blank required fields`() {
        assertFailsWith<ValidationException> {
            add.execute(AddBugCommand(" ", "description", emptyList(), Strength.LOW, Type.DATA))
        }
        assertFailsWith<ValidationException> {
            add.execute(AddBugCommand("name", " ", emptyList(), Strength.LOW, Type.DATA))
        }
    }

    private fun createBug(name: String = "Bug") = add.execute(
        AddBugCommand(name, "Description", listOf("tag"), Strength.MEDIUM, Type.SYSTEM),
    ).bug
}
