package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.DatingScreen
import com.example.ui.screens.MatchesScreen
import com.example.ui.screens.QuizScreen
import com.example.ui.screens.WelcomeScreen
import com.example.ui.theme.DatingAppTheme
import com.example.viewmodel.DatingViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            DatingAppTheme {
                DatingAppRoot()
            }
        }
    }
}

@Composable
fun DatingAppRoot(
    viewModel: DatingViewModel = viewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Surface(modifier = Modifier.fillMaxSize()) {
        AnimatedContent(
            targetState = uiState.screen,
            transitionSpec = {
                fadeIn(animationSpec = tween(280)) togetherWith fadeOut(animationSpec = tween(220))
            },
            label = "app_screen_transition",
        ) { screen ->
            when (screen) {
                DatingScreen.Welcome -> {
                    WelcomeScreen(
                        userName = uiState.userName,
                        onNameChange = viewModel::updateUserName,
                        onStartClick = viewModel::startQuiz,
                    )
                }

                DatingScreen.Quiz -> {
                    QuizScreen(
                        question = uiState.currentQuestion,
                        totalQuestions = uiState.totalQuestions,
                        selectedOptionId = uiState.selectedOptionIdForCurrent,
                        isLastQuestion = uiState.isLastQuestion,
                        onSelectOption = { optionId ->
                            viewModel.selectOption(uiState.currentQuestionIndex, optionId)
                        },
                        onNextClick = viewModel::nextQuestion,
                        onBackClick = viewModel::previousQuestion,
                    )
                }

                DatingScreen.Matches -> {
                    MatchesScreen(
                        userName = uiState.userName,
                        archetype = uiState.computedArchetype,
                        phase = uiState.matchesPhase,
                        loadingProgress = uiState.loadingProgress,
                        loadingStatusIndex = uiState.loadingStatusIndex,
                        crackSeed = uiState.crackSeed,
                        onReplayClick = viewModel::replayMatchesSequence,
                        onRestartClick = viewModel::restartApp,
                    )
                }
            }
        }
    }
}
