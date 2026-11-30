package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.model.DatingQuestions
import com.example.model.DatingScreen
import com.example.model.MatchesPhase
import com.example.viewmodel.DatingViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `app name matches The Dating App`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("The Dating App", appName)
    }

    @Test
    fun `completing five questions transitions to matches crack and postit note`() = runTest(testDispatcher) {
        val vm = DatingViewModel()
        assertEquals(DatingScreen.Welcome, vm.uiState.value.screen)

        vm.updateUserName("Alex")
        vm.startQuiz()
        assertEquals(DatingScreen.Quiz, vm.uiState.value.screen)
        assertEquals(5, vm.uiState.value.totalQuestions)

        DatingQuestions.all.forEachIndexed { idx, question ->
            assertEquals(idx, vm.uiState.value.currentQuestionIndex)
            vm.selectOption(idx, question.options.first().id)
            vm.nextQuestion()
        }

        assertEquals(DatingScreen.Matches, vm.uiState.value.screen)
        assertEquals(MatchesPhase.LOADING, vm.uiState.value.matchesPhase)

        // Advance past loading milestones + freeze to reach cracking phase
        advanceTimeBy(3800L)
        assertEquals(MatchesPhase.CRACKING, vm.uiState.value.matchesPhase)

        // Advance past crack reveal delay to reach Post-it note phase
        advanceTimeBy(800L)
        assertEquals(MatchesPhase.NOTE_REVEALED, vm.uiState.value.matchesPhase)
    }
}
