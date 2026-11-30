package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.DatingQuestions
import com.example.model.MatchesPhase
import com.example.model.PersonalityArchetype
import com.example.ui.components.CrackedGlassOverlay
import com.example.ui.components.PostItNoteCard
import kotlinx.coroutines.launch

@Composable
fun MatchesScreen(
    userName: String,
    archetype: PersonalityArchetype,
    phase: MatchesPhase,
    loadingProgress: Float,
    loadingStatusIndex: Int,
    crackSeed: Int,
    onReplayClick: () -> Unit,
    onRestartClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onRestartClick)

    val haptic = LocalHapticFeedback.current
    val isCracked = phase == MatchesPhase.CRACKING || phase == MatchesPhase.NOTE_REVEALED
    val isNoteVisible = phase == MatchesPhase.NOTE_REVEALED

    // Choreographed shatter animations
    val crackProgress = remember(crackSeed) { Animatable(0f) }
    val impactFlash = remember(crackSeed) { Animatable(0f) }
    val shakeOffsetX = remember(crackSeed) { Animatable(0f) }
    val shakeOffsetY = remember(crackSeed) { Animatable(0f) }
    val crackedTilt = remember(crackSeed) { Animatable(0f) }

    // Post-it slap-on entrance physics
    val noteScale = remember(crackSeed) { Animatable(1.38f) }
    val noteAlpha = remember(crackSeed) { Animatable(0f) }
    val noteRotation = remember(crackSeed) { Animatable(-10f) }

    LaunchedEffect(phase, crackSeed) {
        when (phase) {
            MatchesPhase.LOADING -> {
                crackProgress.snapTo(0f)
                impactFlash.snapTo(0f)
                shakeOffsetX.snapTo(0f)
                shakeOffsetY.snapTo(0f)
                crackedTilt.snapTo(0f)
                noteScale.snapTo(1.38f)
                noteAlpha.snapTo(0f)
                noteRotation.snapTo(-10f)
            }

            MatchesPhase.CRACKING -> {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)

                launch {
                    crackProgress.animateTo(
                        targetValue = 1f,
                        animationSpec = tween(durationMillis = 270, easing = FastOutSlowInEasing),
                    )
                }
                launch {
                    impactFlash.snapTo(0.68f)
                    impactFlash.animateTo(0f, animationSpec = tween(durationMillis = 220))
                }
                launch {
                    val shakes = listOf(18f, -16f, 12f, -9f, 5f, -3f, 0f)
                    for (x in shakes) {
                        shakeOffsetX.animateTo(x, animationSpec = tween(26))
                    }
                }
                launch {
                    val shakesY = listOf(-12f, 14f, -8f, 6f, -3f, 0f)
                    for (y in shakesY) {
                        shakeOffsetY.animateTo(y, animationSpec = tween(28))
                    }
                }
                launch {
                    crackedTilt.animateTo(1.1f, animationSpec = tween(180))
                }
            }

            MatchesPhase.NOTE_REVEALED -> {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                launch {
                    noteAlpha.animateTo(1f, animationSpec = tween(140))
                }
                launch {
                    noteScale.animateTo(
                        targetValue = 1f,
                        animationSpec = spring(
                            dampingRatio = 0.56f,
                            stiffness = Spring.StiffnessMediumLow,
                        ),
                    )
                }
                launch {
                    noteRotation.animateTo(
                        targetValue = -3.2f,
                        animationSpec = spring(
                            dampingRatio = 0.62f,
                            stiffness = Spring.StiffnessLow,
                        ),
                    )
                }
            }
        }
    }

    val underlyingAlpha by animateFloatAsState(
        targetValue = if (isNoteVisible) 0.58f else if (isCracked) 0.82f else 1f,
        animationSpec = tween(260),
        label = "underlying_alpha",
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
    ) {
        // Layer 1: "Your Matches" loading screen (shakes and freezes when screen cracks)
        MatchesLoadingContent(
            userName = userName,
            archetype = archetype,
            loadingProgress = loadingProgress,
            loadingStatusIndex = loadingStatusIndex,
            isFrozen = isCracked,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    translationX = shakeOffsetX.value
                    translationY = shakeOffsetY.value
                    rotationZ = crackedTilt.value
                    alpha = underlyingAlpha
                },
        )

        // Layer 2: Shattered tempered glass overlay
        if (isCracked) {
            CrackedGlassOverlay(
                crackProgress = crackProgress.value,
                impactFlashAlpha = impactFlash.value,
                seed = crackSeed,
                modifier = Modifier.fillMaxSize(),
            )
        }

        // Layer 3: Handwritten Post-it Note slapped onto the cracked screen
        if (isNoteVisible) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 24.dp),
                contentAlignment = Alignment.Center,
            ) {
                PostItNoteCard(
                    archetypeTitle = stringResource(archetype.titleRes),
                    modifier = Modifier.graphicsLayer {
                        scaleX = noteScale.value
                        scaleY = noteScale.value
                        alpha = noteAlpha.value
                        rotationZ = noteRotation.value
                    },
                )
            }
        }

        // Layer 4: Subtle bottom action buttons once the joke lands
        AnimatedVisibility(
            visible = isNoteVisible,
            enter = fadeIn(tween(350, delayMillis = 320)) +
                slideInVertically(tween(350, delayMillis = 320)) { it / 2 },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = 24.dp, vertical = 20.dp),
        ) {
            Row(
                modifier = Modifier.widthIn(max = 420.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedButton(
                    onClick = onReplayClick,
                    shape = CircleShape,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.onBackground.copy(alpha = 0.25f)),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.9f),
                        contentColor = MaterialTheme.colorScheme.onSurface,
                    ),
                    contentPadding = PaddingValues(horizontal = 20.dp, vertical = 14.dp),
                    modifier = Modifier
                        .height(52.dp)
                        .testTag("matches_replay_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Replay,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.postit_replay_crack),
                        style = MaterialTheme.typography.labelLarge,
                    )
                }

                FilledTonalButton(
                    onClick = onRestartClick,
                    shape = CircleShape,
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                    contentPadding = PaddingValues(horizontal = 24.dp, vertical = 14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("matches_start_over_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Refresh,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.postit_start_over),
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        }
    }
}

@Composable
private fun MatchesLoadingContent(
    userName: String,
    archetype: PersonalityArchetype,
    loadingProgress: Float,
    loadingStatusIndex: Int,
    isFrozen: Boolean,
    modifier: Modifier = Modifier,
) {
    val trimmedName = userName.trim()
    val statusResId = DatingQuestions.loadingStatusResIds
        .getOrElse(loadingStatusIndex) { R.string.matches_status_5 }

    Box(
        modifier = modifier
            .statusBarsPadding()
            .navigationBarsPadding(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 560.dp)
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = stringResource(R.string.matches_title),
                style = MaterialTheme.typography.displayMedium,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(18.dp))

            // Personality Profile Result Pill Card
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                tonalElevation = 1.dp,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = archetype.icon,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (trimmedName.isNotEmpty()) {
                                stringResource(R.string.matches_profile_ready_named, trimmedName)
                            } else {
                                stringResource(R.string.matches_profile_ready_default)
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Text(
                            text = stringResource(archetype.titleRes),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = stringResource(archetype.traitsRes),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))

            // Pulsing Heart Match Radar
            PulsingMatchRadar(
                isFrozen = isFrozen,
                modifier = Modifier.size(188.dp),
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Animated status line
            AnimatedContent(
                targetState = statusResId,
                transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(180)) },
                label = "loading_status_text",
            ) { currentRes ->
                Text(
                    text = stringResource(currentRes),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Center,
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Progress Bar + Percentage
            LinearProgressIndicator(
                progress = { loadingProgress.coerceIn(0f, 1f) },
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.outlineVariant,
                strokeCap = StrokeCap.Round,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
                    .clip(CircleShape),
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = stringResource(R.string.matches_percent_format, (loadingProgress * 100).toInt()),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
            )

            Spacer(modifier = Modifier.weight(1f))

            // Teaser placeholder silhouettes of upcoming matches (adds authenticity before the crack)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                repeat(3) {
                    MatchSkeletonPreviewCard(modifier = Modifier.weight(1f))
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun PulsingMatchRadar(
    isFrozen: Boolean,
    modifier: Modifier = Modifier,
) {
    val primaryColor = MaterialTheme.colorScheme.primary
    val containerColor = MaterialTheme.colorScheme.primaryContainer

    val pulsePhase = if (isFrozen) {
        0.55f
    } else {
        val infiniteTransition = rememberInfiniteTransition(label = "radar_pulse")
        val value by infiniteTransition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(1500, easing = LinearEasing),
                repeatMode = RepeatMode.Restart,
            ),
            label = "radar_ring_progress",
        )
        value
    }

    val heartScale = if (isFrozen) {
        1.04f
    } else {
        val infiniteTransition = rememberInfiniteTransition(label = "heart_beat")
        val value by infiniteTransition.animateFloat(
            initialValue = 0.94f,
            targetValue = 1.08f,
            animationSpec = infiniteRepeatable(
                animation = tween(650, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "heart_scale",
        )
        value
    }

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val maxRadius = size.minDimension / 2f
            val ring1 = pulsePhase
            val ring2 = (pulsePhase + 0.5f) % 1f

            listOf(ring1, ring2).forEach { progress ->
                val radius = maxRadius * (0.28f + 0.72f * progress)
                val alpha = (1f - progress) * 0.45f
                drawCircle(
                    color = primaryColor.copy(alpha = alpha),
                    radius = radius,
                    style = Stroke(width = 2.5.dp.toPx()),
                )
            }
        }

        Surface(
            shape = CircleShape,
            color = containerColor,
            shadowElevation = 6.dp,
            modifier = Modifier
                .size(78.dp)
                .graphicsLayer {
                    scaleX = heartScale
                    scaleY = heartScale
                },
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Rounded.Favorite,
                    contentDescription = null,
                    tint = primaryColor,
                    modifier = Modifier.size(36.dp),
                )
            }
        }
    }
}

@Composable
private fun MatchSkeletonPreviewCard(
    modifier: Modifier = Modifier,
) {
    val shimmerFill: Color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.75f)
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier.height(92.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(shimmerFill),
            )
            Spacer(modifier = Modifier.height(10.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.75f)
                    .height(8.dp)
                    .clip(CircleShape)
                    .background(shimmerFill),
            )
            Spacer(modifier = Modifier.height(6.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.5f)
                    .height(6.dp)
                    .clip(CircleShape)
                    .background(shimmerFill.copy(alpha = 0.5f)),
            )
        }
    }
}
