package com.karanchuk.auratesttask

import com.karanchuk.auratesttask.repository.action.ActionRepository
import com.karanchuk.auratesttask.repository.action.domain.GetActionUseCaseImpl
import com.karanchuk.auratesttask.repository.action.domain.model.DomainAction
import com.karanchuk.auratesttask.repository.action.domain.model.DomainActionType
import io.mockk.coJustRun
import io.mockk.coVerify
import io.mockk.impl.annotations.MockK
import io.mockk.junit4.MockKRule
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import java.time.DayOfWeek
import java.time.LocalDate
import kotlin.random.Random

class GetActionUceCaseImplTest {

    @get:Rule
    val mockkRule = MockKRule(this)

    @MockK
    private lateinit var mockActionRepository: ActionRepository

    private lateinit var getActionUseCase: GetActionUseCaseImpl

    private val today = LocalDate.now().dayOfWeek
    private val tomorrow = today.plus(1)
    private val yesterday = today.minus(1)
    private val random = Random(100)

    // Helper to create test DomainAction instances
    private fun createTestAction(
        id: Int = random.nextInt(),
        type: DomainActionType = DomainActionType.Animate360, // Default to a non-Toast type
        enabled: Boolean = true,
        priority: Int = 10,
        validDays: List<DayOfWeek> = listOf(today),
        coolDown: Long = 1000L, // 1 second
        lastUsed: Long = System.currentTimeMillis() - 2000L // Cooldown passed
    ): DomainAction {
        // Ensure your DomainAction has a constructor that matches these parameters
        // This is an example, adjust to your actual DomainAction structure
        return DomainAction(
            id = id,
            type = type,
            enabled = enabled,
            priority = priority,
            validDays = validDays,
            coolDown = coolDown,
            lastUsed = lastUsed
        )
    }

    @Before
    fun setUp() {
        // This will be called before each test
        coJustRun { mockActionRepository.updateActionLastUsed(any()) } // Mock the suspend function
        getActionUseCase = GetActionUseCaseImpl(mockActionRepository)
    }

    @Test
    fun `invoke with empty actions list returns null`() = runTest {
        val result = getActionUseCase.invoke(emptyList(), isOnline = true)
        assertNull(result)
        coVerify(exactly = 0) { mockActionRepository.updateActionLastUsed(any()) }
    }

    @Test
    fun `invoke returns null if no action is enabled`() = runTest {
        val actions = listOf(createTestAction(enabled = false))
        val result = getActionUseCase.invoke(actions, isOnline = true)
        assertNull(result)
    }

    @Test
    fun `invoke returns null if no action is valid today`() = runTest {
        val actions = listOf(createTestAction(validDays = listOf(tomorrow, yesterday)))
        val result = getActionUseCase.invoke(actions, isOnline = true)
        assertNull(result)
    }

    @Test
    fun `invoke returns null if all actions are on cooldown`() = runTest {
        val actions = listOf(createTestAction(lastUsed = System.currentTimeMillis() - 500L, coolDown = 1000L)) // Still on cooldown
        val result = getActionUseCase.invoke(actions, isOnline = true)
        assertNull(result)
    }

    @Test
    fun `invoke selects highest priority action among valid actions`() = runTest {
        val highPriorityAction = createTestAction(priority = 20)
        val lowPriorityAction = createTestAction(priority = 10)
        val actions = listOf(lowPriorityAction, highPriorityAction)

        val result = getActionUseCase.invoke(actions, isOnline = true)

        assertNotNull(result)
        assertEquals(highPriorityAction.id, result?.id)
        coVerify { mockActionRepository.updateActionLastUsed(highPriorityAction.id) }
    }

    @Test
    fun `invoke returns null for Toast action when offline`() = runTest {
        val toastAction = createTestAction(type = DomainActionType.Toast)
        val actions = listOf(toastAction)

        val result = getActionUseCase.invoke(actions, isOnline = false)

        assertNull(result)
        coVerify(exactly = 0) { mockActionRepository.updateActionLastUsed(any()) }
    }

    @Test
    fun `invoke returns Toast action when online`() = runTest {
        val toastAction = createTestAction(type = DomainActionType.Toast)
        val actions = listOf(toastAction)

        val result = getActionUseCase.invoke(actions, isOnline = true)

        assertNotNull(result)
        assertEquals(toastAction.id, result?.id)
        coVerify { mockActionRepository.updateActionLastUsed(toastAction.id) }
    }

    @Test
    fun `invoke returns non-Toast action even when offline`() = runTest {
        val callAction = createTestAction(type = DomainActionType.ContactChooser) // Using a non-Toast type
        val actions = listOf(callAction)

        val result = getActionUseCase.invoke(actions, isOnline = false)

        assertNotNull(result)
        assertEquals(callAction.id, result?.id)
        coVerify { mockActionRepository.updateActionLastUsed(callAction.id) }
    }

    @Test
    fun `invoke with multiple top priority actions returns one of them`() = runTest {
        // This test can verify *that* an action is returned, but not *which one* due to shuffle.
        // It also verifies that updateActionLastUsed is called with the ID of *some* top action.
        val action1 = createTestAction(priority = 20)
        val action2 = createTestAction(priority = 20)
        val action3 = createTestAction(priority = 10)
        val actions = listOf(action1, action2, action3)

        val result = getActionUseCase.invoke(actions, isOnline = true)

        assertNotNull(result)
        assertTrue(result?.id == action1.id || result?.id == action2.id)
        coVerify { mockActionRepository.updateActionLastUsed(result!!.id) } // result is not null here
    }

    @Test
    fun `invoke with multiple top priority Toast actions offline returns null`() = runTest {
        val toast1 = createTestAction(type = DomainActionType.Toast, priority = 20)
        val toast2 = createTestAction(type = DomainActionType.Toast, priority = 20)
        val actions = listOf(toast1, toast2)

        val result = getActionUseCase.invoke(actions, isOnline = false)
        assertNull(result)
    }

    @Test
    fun `invoke with mixed top priority actions (Toast and non-Toast) offline selects non-Toast`() = runTest {
        val toastAction = createTestAction(type = DomainActionType.Toast, priority = 20)
        val callAction = createTestAction(type = DomainActionType.ContactChooser, priority = 20)
        val actions = listOf(toastAction, callAction)

        val result = getActionUseCase.invoke(actions, isOnline = false)

        assertNotNull(result)
        assertEquals(callAction.id, result?.id) // Expect the non-Toast action
        coVerify { mockActionRepository.updateActionLastUsed(callAction.id) }
    }

    @Test
    fun `invoke with only disabled actions returns null and does not update last used`() = runTest {
        val actions = listOf(
            createTestAction(enabled = false, priority = 20),
            createTestAction(enabled = false, priority = 10)
        )
        val result = getActionUseCase.invoke(actions, isOnline = true)
        assertNull(result)
        coVerify(exactly = 0) { mockActionRepository.updateActionLastUsed(any()) }
    }

    @Test
    fun `invoke when all valid actions fail isOnline check for Toast returns null`() = runTest {
        val actions = listOf(
            createTestAction(type = DomainActionType.Toast, priority = 20),
            createTestAction(type = DomainActionType.Toast, priority = 10)
        )
        val result = getActionUseCase.invoke(actions, isOnline = false)
        assertNull(result)
    }
}