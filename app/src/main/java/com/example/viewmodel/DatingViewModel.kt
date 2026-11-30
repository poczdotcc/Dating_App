package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.model.DatingQuestions
import com.example.model.DatingScreen
import com.example.model.DatingUiState
import com.example.model.MatchesPhase
import com.example.model.PersonalityArchetype
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class DatingViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(DatingUiState())
    val uiState: StateFlow<DatingUiState> = _uiState.asStateFlow()

    private var matchesSequenceJob: Job? = null

    fun updateUserName(name: String) {
        if (name.length <= 24) {
            _uiState.update { it.copy(userName = name) }
        }
    }

    fun startQuiz() {
        matchesSequenceJob?.cancel()
        _uiState.update {
            it.copy(
                screen = DatingScreen.Quiz,
                currentQuestionIndex = 0,
            )
        }
    }

    fun selectOption(questionIndex: Int, optionId: String) {
        _uiState.update { state ->
            state.copy(
                selectedAnswers = state.selectedAnswers + (questionIndex to optionId),
            )
        }
    }

    fun nextQuestion() {
        val current = _uiState.value
        if (current.selectedOptionIdForCurrent == null) return

        if (current.isLastQuestion) {
            val archetype = computeArchetype(current.selectedAnswers)
            _uiState.update {
                it.copy(
                    computedArchetype = archetype,
                    screen = DatingScreen.Matches,
                )
            }
            launchMatchesSequence()
        } else {
            _uiState.update {
                it.copy(currentQuestionIndex = it.currentQuestionIndex + 1)
            }
        }
    }

    fun previousQuestion() {
        val current = _uiState.value
        if (current.currentQuestionIndex > 0) {
            _uiState.update {
                it.copy(currentQuestionIndex = it.currentQuestionIndex - 1)
            }
        } else {
            _uiState.update {
                it.copy(screen = DatingScreen.Welcome)
            }
        }
    }

    fun replayMatchesSequence() {
        launchMatchesSequence()
    }

    fun restartApp() {
        matchesSequenceJob?.cancel()
        _uiState.value = DatingUiState()
    }

    private fun launchMatchesSequence() {
        matchesSequenceJob?.cancel()
        _uiState.update {
            it.copy(
                matchesPhase = MatchesPhase.LOADING,
                loadingProgress = 0.04f,
                loadingStatusIndex = 0,
                crackSeed = it.crackSeed + 1,
            )
        }

        matchesSequenceJob = viewModelScope.launch {
            val milestones = listOf(
                Triple(0, 0.24f, 620L),
                Triple(1, 0.49f, 650L),
                Triple(2, 0.74f, 700L),
                Triple(3, 0.92f, 640L),
                Triple(4, 0.99f, 680L),
            )

            for ((statusIndex, targetProgress, stepDurationMs) in milestones) {
                val startProgress = _uiState.value.loadingProgress
                _uiState.update { it.copy(loadingStatusIndex = statusIndex) }

                val frames = 16
                val frameDelay = stepDurationMs / frames
                for (frame in 1..frames) {
                    delay(frameDelay)
                    val fraction = frame.toFloat() / frames
                    val progress = startProgress + (targetProgress - startProgress) * fraction
                    _uiState.update { it.copy(loadingProgress = progress) }
                }
            }

            // Brief suspenseful freeze at 99% right before the glass shatters
            delay(360L)
            _uiState.update { it.copy(matchesPhase = MatchesPhase.CRACKING) }

            // Let the user register the shattered glass before the Post-it note slaps down
            delay(640L)
            _uiState.update { it.copy(matchesPhase = MatchesPhase.NOTE_REVEALED) }
        }
    }

    private fun computeArchetype(answers: Map<Int, String>): PersonalityArchetype {
        val counts = mutableMapOf<PersonalityArchetype, Int>()
        for ((questionIndex, optionId) in answers) {
            val question = DatingQuestions.all.getOrNull(questionIndex) ?: continue
            val option = question.options.firstOrNull { it.id == optionId } ?: continue
            counts[option.archetype] = (counts[option.archetype] ?: 0) + 1
        }
        return counts.maxByOrNull { it.value }?.key ?: PersonalityArchetype.MIDNIGHT_ROMANTIC
    }
}
