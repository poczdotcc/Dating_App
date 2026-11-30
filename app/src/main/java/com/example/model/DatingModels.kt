package com.example.model

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Coffee
import androidx.compose.material.icons.rounded.Dining
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.LocalBar
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Mood
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Nightlife
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.VolunteerActivism
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.R

enum class PersonalityArchetype(
    @StringRes val titleRes: Int,
    @StringRes val traitsRes: Int,
    val icon: ImageVector,
) {
    MIDNIGHT_ROMANTIC(
        titleRes = R.string.archetype_romantic_title,
        traitsRes = R.string.archetype_romantic_traits,
        icon = Icons.Rounded.Favorite,
    ),
    SPONTANEOUS_SPARK(
        titleRes = R.string.archetype_spark_title,
        traitsRes = R.string.archetype_spark_traits,
        icon = Icons.Rounded.Bolt,
    ),
    COZY_CONNOISSEUR(
        titleRes = R.string.archetype_cozy_title,
        traitsRes = R.string.archetype_cozy_traits,
        icon = Icons.Rounded.Coffee,
    ),
    PLAYFUL_CHARMER(
        titleRes = R.string.archetype_charmer_title,
        traitsRes = R.string.archetype_charmer_traits,
        icon = Icons.Rounded.AutoAwesome,
    ),
}

data class QuizOption(
    val id: String,
    @StringRes val titleRes: Int,
    @StringRes val subtitleRes: Int,
    val icon: ImageVector,
    val archetype: PersonalityArchetype,
)

data class QuizQuestion(
    val index: Int,
    @StringRes val categoryRes: Int,
    @StringRes val promptRes: Int,
    val options: List<QuizOption>,
)

enum class MatchesPhase {
    LOADING,
    CRACKING,
    NOTE_REVEALED,
}

sealed interface DatingScreen {
    data object Welcome : DatingScreen
    data object Quiz : DatingScreen
    data object Matches : DatingScreen
}

data class DatingUiState(
    val screen: DatingScreen = DatingScreen.Welcome,
    val userName: String = "",
    val currentQuestionIndex: Int = 0,
    val selectedAnswers: Map<Int, String> = emptyMap(),
    val computedArchetype: PersonalityArchetype = PersonalityArchetype.MIDNIGHT_ROMANTIC,
    val matchesPhase: MatchesPhase = MatchesPhase.LOADING,
    val loadingProgress: Float = 0f,
    val loadingStatusIndex: Int = 0,
    val crackSeed: Int = 0,
) {
    val totalQuestions: Int get() = DatingQuestions.all.size
    val currentQuestion: QuizQuestion get() = DatingQuestions.all[currentQuestionIndex]
    val selectedOptionIdForCurrent: String? get() = selectedAnswers[currentQuestionIndex]
    val isLastQuestion: Boolean get() = currentQuestionIndex == totalQuestions - 1
}

object DatingQuestions {
    val all: List<QuizQuestion> = listOf(
        QuizQuestion(
            index = 0,
            categoryRes = R.string.q1_category,
            promptRes = R.string.q1_prompt,
            options = listOf(
                QuizOption("q1_dinner", R.string.q1_opt1_title, R.string.q1_opt1_sub, Icons.Rounded.Restaurant, PersonalityArchetype.MIDNIGHT_ROMANTIC),
                QuizOption("q1_street", R.string.q1_opt2_title, R.string.q1_opt2_sub, Icons.Rounded.Explore, PersonalityArchetype.SPONTANEOUS_SPARK),
                QuizOption("q1_arcade", R.string.q1_opt3_title, R.string.q1_opt3_sub, Icons.Rounded.SportsEsports, PersonalityArchetype.PLAYFUL_CHARMER),
                QuizOption("q1_coffee", R.string.q1_opt4_title, R.string.q1_opt4_sub, Icons.Rounded.Coffee, PersonalityArchetype.COZY_CONNOISSEUR),
            ),
        ),
        QuizQuestion(
            index = 1,
            categoryRes = R.string.q2_category,
            promptRes = R.string.q2_prompt,
            options = listOf(
                QuizOption("q2_dancing", R.string.q2_opt1_title, R.string.q2_opt1_sub, Icons.Rounded.Nightlife, PersonalityArchetype.SPONTANEOUS_SPARK),
                QuizOption("q2_movie", R.string.q2_opt2_title, R.string.q2_opt2_sub, Icons.Rounded.Movie, PersonalityArchetype.COZY_CONNOISSEUR),
                QuizOption("q2_hosting", R.string.q2_opt3_title, R.string.q2_opt3_sub, Icons.Rounded.Groups, PersonalityArchetype.MIDNIGHT_ROMANTIC),
                QuizOption("q2_newspot", R.string.q2_opt4_title, R.string.q2_opt4_sub, Icons.Rounded.LocalBar, PersonalityArchetype.PLAYFUL_CHARMER),
            ),
        ),
        QuizQuestion(
            index = 2,
            categoryRes = R.string.q3_category,
            promptRes = R.string.q3_prompt,
            options = listOf(
                QuizOption("q3_voice", R.string.q3_opt1_title, R.string.q3_opt1_sub, Icons.Rounded.Mic, PersonalityArchetype.PLAYFUL_CHARMER),
                QuizOption("q3_novels", R.string.q3_opt2_title, R.string.q3_opt2_sub, Icons.Rounded.ChatBubbleOutline, PersonalityArchetype.MIDNIGHT_ROMANTIC),
                QuizOption("q3_memes", R.string.q3_opt3_title, R.string.q3_opt3_sub, Icons.Rounded.Mood, PersonalityArchetype.COZY_CONNOISSEUR),
                QuizOption("q3_meetup", R.string.q3_opt4_title, R.string.q3_opt4_sub, Icons.Rounded.Forum, PersonalityArchetype.SPONTANEOUS_SPARK),
            ),
        ),
        QuizQuestion(
            index = 3,
            categoryRes = R.string.q4_category,
            promptRes = R.string.q4_prompt,
            options = listOf(
                QuizOption("q4_kind", R.string.q4_opt1_title, R.string.q4_opt1_sub, Icons.Rounded.VolunteerActivism, PersonalityArchetype.MIDNIGHT_ROMANTIC),
                QuizOption("q4_humor", R.string.q4_opt2_title, R.string.q4_opt2_sub, Icons.Rounded.LocalFireDepartment, PersonalityArchetype.PLAYFUL_CHARMER),
                QuizOption("q4_niche", R.string.q4_opt3_title, R.string.q4_opt3_sub, Icons.Rounded.MusicNote, PersonalityArchetype.SPONTANEOUS_SPARK),
                QuizOption("q4_ontime", R.string.q4_opt4_title, R.string.q4_opt4_sub, Icons.Rounded.Schedule, PersonalityArchetype.COZY_CONNOISSEUR),
            ),
        ),
        QuizQuestion(
            index = 4,
            categoryRes = R.string.q5_category,
            promptRes = R.string.q5_prompt,
            options = listOf(
                QuizOption("q5_forever", R.string.q5_opt1_title, R.string.q5_opt1_sub, Icons.Rounded.Favorite, PersonalityArchetype.MIDNIGHT_ROMANTIC),
                QuizOption("q5_spark", R.string.q5_opt2_title, R.string.q5_opt2_sub, Icons.Rounded.Bolt, PersonalityArchetype.SPONTANEOUS_SPARK),
                QuizOption("q5_apps", R.string.q5_opt3_title, R.string.q5_opt3_sub, Icons.Rounded.Dining, PersonalityArchetype.COZY_CONNOISSEUR),
                QuizOption("q5_jokes", R.string.q5_opt4_title, R.string.q5_opt4_sub, Icons.Rounded.AutoAwesome, PersonalityArchetype.PLAYFUL_CHARMER),
            ),
        ),
    )

    val loadingStatusResIds: List<Int> = listOf(
        R.string.matches_status_1,
        R.string.matches_status_2,
        R.string.matches_status_3,
        R.string.matches_status_4,
        R.string.matches_status_5,
    )
}
