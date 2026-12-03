package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Speed
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.DifficultyLevel
import com.example.data.model.TestPhase
import com.example.ui.components.Esp32ModuleIllustration
import com.example.ui.components.EspStatusPill
import com.example.ui.theme.LocalVitalColors
import com.example.ui.theme.MetricMDStyle
import com.example.ui.theme.MetricXLStyle
import com.example.ui.viewmodel.ActiveSessionState
import com.example.ui.viewmodel.CompletedResultState
import com.example.ui.viewmodel.ReactionUiState

@Composable
fun PruebaScreen(
    uiState: ReactionUiState,
    onToggleEsp: () -> Unit,
    onSelectLevel: (DifficultyLevel) -> Unit,
    onStartTest: () -> Unit,
    onManualTap: () -> Unit,
    onFinishTest: () -> Unit,
    onRepeatTest: () -> Unit,
    onViewProgress: () -> Unit,
    bottomContentPadding: Dp,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()

    if (uiState.testPhase == TestPhase.ACTIVE || uiState.testPhase == TestPhase.RESULTS) {
        BackHandler {
            onRepeatTest()
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxWidth()
                .verticalScroll(scrollState)
                .statusBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(top = 18.dp, bottom = bottomContentPadding),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.test_title),
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = stringResource(R.string.test_subtitle),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                EspStatusPill(
                    connected = uiState.espConnected,
                    compact = true,
                    onToggle = onToggleEsp
                )
            }

            AnimatedContent(
                targetState = uiState.testPhase,
                transitionSpec = {
                    (fadeIn(tween(240)) + scaleIn(initialScale = 0.96f, animationSpec = tween(240)))
                        .togetherWith(fadeOut(tween(160)))
                },
                label = "testPhaseTransition"
            ) { phase ->
                when (phase) {
                    TestPhase.SETUP -> SetupPhaseContent(
                        espConnected = uiState.espConnected,
                        selectedLevel = uiState.selectedLevel,
                        onSelectLevel = onSelectLevel,
                        onStartTest = onStartTest
                    )
                    TestPhase.ACTIVE -> ActivePhaseContent(
                        selectedLevel = uiState.selectedLevel,
                        session = uiState.activeSession,
                        onManualTap = onManualTap,
                        onFinishTest = onFinishTest
                    )
                    TestPhase.RESULTS -> ResultsPhaseContent(
                        result = uiState.lastResult,
                        onRepeatTest = onRepeatTest,
                        onViewProgress = onViewProgress
                    )
                }
            }
        }
    }
}

@Composable
private fun SetupPhaseContent(
    espConnected: Boolean,
    selectedLevel: DifficultyLevel,
    onSelectLevel: (DifficultyLevel) -> Unit,
    onStartTest: () -> Unit
) {
    val vital = LocalVitalColors.current
    Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
        // ESP32 Module Card
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = vital.cardElevated,
            shadowElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Esp32ModuleIllustration(connected = espConnected)
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (espConnected) {
                            stringResource(R.string.esp_module_ready)
                        } else {
                            stringResource(R.string.esp_module_disconnected)
                        },
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (espConnected) {
                            stringResource(R.string.esp_module_instruction)
                        } else {
                            stringResource(R.string.esp_module_offline_hint)
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Difficulty Selection
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = stringResource(R.string.choose_difficulty),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )

            DifficultyCard(
                title = stringResource(R.string.level_normal),
                description = stringResource(R.string.level_normal_desc),
                badgeText = stringResource(R.string.level_normal_badge),
                icon = Icons.Outlined.Shield,
                iconContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                iconTint = MaterialTheme.colorScheme.secondary,
                selectedRingColor = vital.emeraldAccent,
                selected = selectedLevel == DifficultyLevel.NORMAL,
                onClick = { onSelectLevel(DifficultyLevel.NORMAL) },
                testTag = "level_normal"
            )

            DifficultyCard(
                title = stringResource(R.string.level_medium),
                description = stringResource(R.string.level_medium_desc),
                badgeText = null,
                icon = Icons.Outlined.Speed,
                iconContainerColor = MaterialTheme.colorScheme.tertiaryContainer,
                iconTint = MaterialTheme.colorScheme.tertiary,
                selectedRingColor = MaterialTheme.colorScheme.tertiary,
                selected = selectedLevel == DifficultyLevel.MEDIO,
                onClick = { onSelectLevel(DifficultyLevel.MEDIO) },
                testTag = "level_medio"
            )

            DifficultyCard(
                title = stringResource(R.string.level_hard),
                description = stringResource(R.string.level_hard_desc),
                badgeText = null,
                icon = Icons.Rounded.Bolt,
                iconContainerColor = MaterialTheme.colorScheme.errorContainer,
                iconTint = MaterialTheme.colorScheme.error,
                selectedRingColor = MaterialTheme.colorScheme.error,
                selected = selectedLevel == DifficultyLevel.DIFICIL,
                onClick = { onSelectLevel(DifficultyLevel.DIFICIL) },
                testTag = "level_dificil"
            )
        }

        // Start CTA
        Button(
            onClick = onStartTest,
            shape = RoundedCornerShape(20.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp),
            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 16.dp),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 60.dp)
                .testTag("begin_test_button")
        ) {
            Icon(
                imageVector = Icons.Rounded.PlayArrow,
                contentDescription = null,
                modifier = Modifier.size(26.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = stringResource(R.string.cta_begin_test),
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}

@Composable
private fun DifficultyCard(
    title: String,
    description: String,
    badgeText: String?,
    icon: ImageVector,
    iconContainerColor: Color,
    iconTint: Color,
    selectedRingColor: Color,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    val vital = LocalVitalColors.current
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(24.dp),
        color = vital.cardElevated,
        shadowElevation = if (selected) 4.dp else 2.dp,
        border = if (selected) BorderStroke(2.dp, selectedRingColor) else null,
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(iconContainerColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(24.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    if (badgeText != null) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.secondaryContainer
                        ) {
                            Text(
                                text = badgeText,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = description,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun ActivePhaseContent(
    selectedLevel: DifficultyLevel,
    session: ActiveSessionState,
    onManualTap: () -> Unit,
    onFinishTest: () -> Unit
) {
    val vital = LocalVitalColors.current
    val timerFraction by animateFloatAsState(
        targetValue = session.timeLeftSeconds / session.totalSeconds.toFloat(),
        animationSpec = tween(durationMillis = 350, easing = FastOutSlowInEasing),
        label = "timerRing"
    )
    val stimuliFraction by animateFloatAsState(
        targetValue = (session.stimuliCount / session.maxStimuli.toFloat()).coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 300),
        label = "stimuliBar"
    )
    val infiniteTransition = rememberInfiniteTransition(label = "ledPulseRing")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.24f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )

    Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
        // Main Countdown & Live Metrics Card
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = vital.cardElevated,
            shadowElevation = 4.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = "Nivel ${selectedLevel.displayName}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }

                // Circular Countdown Timer
                val primaryColor = MaterialTheme.colorScheme.primary
                Box(
                    modifier = Modifier.size(144.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val strokePx = 10.dp.toPx()
                        drawArc(
                            color = vital.trackGray,
                            startAngle = 0f,
                            sweepAngle = 360f,
                            useCenter = false,
                            style = Stroke(width = strokePx, cap = StrokeCap.Round)
                        )
                        drawArc(
                            color = primaryColor,
                            startAngle = -90f,
                            sweepAngle = 360f * timerFraction,
                            useCenter = false,
                            style = Stroke(width = strokePx, cap = StrokeCap.Round)
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "${session.timeLeftSeconds} s",
                            style = MetricXLStyle,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.testTag("timer_seconds")
                        )
                        Text(
                            text = stringResource(R.string.remaining_label),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = stringResource(R.string.metric_reaction_time),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = session.liveReactionMs?.let { "$it ms" } ?: "--- ms",
                        style = MetricXLStyle,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.testTag("live_reaction_ms")
                    )
                }

                // Progress Bar
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = stringResource(R.string.stimuli_progress),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "${session.stimuliCount} / ${session.maxStimuli}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(12.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.surfaceContainer)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(stimuliFraction)
                                .height(12.dp)
                                .clip(CircleShape)
                                .background(vital.emeraldAccent)
                        )
                    }
                }
            }
        }

        // Hits & Errors Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.secondaryContainer,
                modifier = Modifier.weight(1f)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = stringResource(R.string.hits_label),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        Text(
                            text = "${session.hits}",
                            style = MetricMDStyle,
                            color = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.testTag("live_hits")
                        )
                    }
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.errorContainer,
                modifier = Modifier.weight(1f)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = stringResource(R.string.errors_label),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                        Text(
                            text = "${session.errors}",
                            style = MetricMDStyle,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.testTag("live_errors")
                        )
                    }
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }

        // Interactive Luminous Button
        Surface(
            onClick = onManualTap,
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.primaryContainer,
            shadowElevation = 2.dp,
            border = if (session.isLedLit) BorderStroke(2.dp, vital.emeraldAccent) else null,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 58.dp)
                .testTag("manual_tap_button")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(16.dp)
                        .scale(if (session.isLedLit) pulseScale else 1f)
                        .clip(CircleShape)
                        .background(vital.emeraldAccent)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = stringResource(R.string.press_when_lit),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }

        // Finish Test CTA
        Button(
            onClick = onFinishTest,
            shape = RoundedCornerShape(20.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = vital.finishButtonBg,
                contentColor = vital.finishButtonFg
            ),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .testTag("finish_test_button")
        ) {
            Text(
                text = stringResource(R.string.cta_finish_test),
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}

@Composable
private fun ResultsPhaseContent(
    result: CompletedResultState?,
    onRepeatTest: () -> Unit,
    onViewProgress: () -> Unit
) {
    val vital = LocalVitalColors.current
    val data = result ?: CompletedResultState(
        avgMs = 590,
        bestMs = 510,
        hits = 9,
        errors = 1,
        accuracyPct = 90,
        level = DifficultyLevel.NORMAL
    )

    Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = vital.cardElevated,
            shadowElevation = 4.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.secondaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(36.dp)
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = stringResource(R.string.test_completed_title),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (data.accuracyPct >= 85) {
                            stringResource(R.string.test_completed_subtitle_great)
                        } else {
                            stringResource(R.string.test_completed_subtitle_good)
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }

                // 2x2 Results Grid
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ResultMetricTile(
                            label = stringResource(R.string.avg_label),
                            value = "${data.avgMs} ms",
                            containerColor = MaterialTheme.colorScheme.surfaceContainer,
                            labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            valueColor = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        ResultMetricTile(
                            label = stringResource(R.string.best_time_label),
                            value = "${data.bestMs} ms",
                            containerColor = MaterialTheme.colorScheme.surfaceContainer,
                            labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            valueColor = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ResultMetricTile(
                            label = stringResource(R.string.hits_label),
                            value = "${data.hits}",
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                            labelColor = MaterialTheme.colorScheme.onSecondaryContainer,
                            valueColor = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.weight(1f)
                        )
                        ResultMetricTile(
                            label = stringResource(R.string.errors_label),
                            value = "${data.errors}",
                            containerColor = MaterialTheme.colorScheme.errorContainer,
                            labelColor = MaterialTheme.colorScheme.onErrorContainer,
                            valueColor = MaterialTheme.colorScheme.error,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(
                onClick = onRepeatTest,
                shape = RoundedCornerShape(20.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp)
                    .testTag("repeat_test_button")
            ) {
                Text(
                    text = stringResource(R.string.cta_repeat_test),
                    style = MaterialTheme.typography.labelLarge
                )
            }

            Surface(
                onClick = onViewProgress,
                shape = RoundedCornerShape(20.dp),
                color = vital.cardElevated,
                shadowElevation = 2.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp)
                    .testTag("view_progress_button")
            ) {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(R.string.cta_view_progress),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
private fun ResultMetricTile(
    label: String,
    value: String,
    containerColor: Color,
    labelColor: Color,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(containerColor)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = labelColor
        )
        Text(
            text = value,
            style = MetricMDStyle,
            color = valueColor
        )
    }
}
