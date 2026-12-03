package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.local.TestSessionEntity
import com.example.data.model.DifficultyLevel
import com.example.data.model.ProgressPeriod
import com.example.data.model.TestPhase
import com.example.data.repository.ReactionRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.random.Random

data class ActiveSessionState(
    val timeLeftSeconds: Int = 20,
    val totalSeconds: Int = 20,
    val stimuliCount: Int = 0,
    val maxStimuli: Int = 10,
    val hits: Int = 0,
    val errors: Int = 0,
    val liveReactionMs: Int? = null,
    val isLedLit: Boolean = false
)

data class CompletedResultState(
    val avgMs: Int,
    val bestMs: Int,
    val hits: Int,
    val errors: Int,
    val accuracyPct: Int,
    val level: DifficultyLevel
)

data class DashboardSummary(
    val lastReactionMs: Int = 600,
    val accuracyPct: Int = 92,
    val testsCount: Int = 14,
    val improvementPctText: String = "+29,4 %",
    val recentSummaryText: String = "Nivel Normal • 92 % de aciertos",
    val sparklineValues: List<Int> = listOf(740, 710, 680, 640, 600)
)

data class ProgressSummary(
    val improvementPctText: String = "29,4 %",
    val improvementSubtitle: String = "De 850 ms a 600 ms esta semana",
    val chartValues: List<Int> = listOf(850, 790, 740, 710, 680, 640, 600),
    val chartLabels: List<String> = listOf("Lun", "Mar", "Mié", "Jue", "Vie", "Sáb", "Dom"),
    val totalHits: Int = 62,
    val totalErrors: Int = 8,
    val averageAccuracyPct: Int = 92,
    val historyItems: List<TestSessionEntity> = emptyList()
)

data class ReactionUiState(
    val espConnected: Boolean = true,
    val selectedLevel: DifficultyLevel = DifficultyLevel.NORMAL,
    val testPhase: TestPhase = TestPhase.SETUP,
    val activeSession: ActiveSessionState = ActiveSessionState(),
    val lastResult: CompletedResultState? = null,
    val progressPeriod: ProgressPeriod = ProgressPeriod.SEMANA,
    val dashboard: DashboardSummary = DashboardSummary(),
    val progress: ProgressSummary = ProgressSummary()
)

private data class InternalControlsState(
    val espConnected: Boolean = true,
    val selectedLevel: DifficultyLevel = DifficultyLevel.NORMAL,
    val testPhase: TestPhase = TestPhase.SETUP,
    val activeSession: ActiveSessionState = ActiveSessionState(),
    val lastResult: CompletedResultState? = null,
    val progressPeriod: ProgressPeriod = ProgressPeriod.SEMANA
)

class ReactionViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: ReactionRepository

    private val controlsState = MutableStateFlow(InternalControlsState())
    private var testJob: Job? = null
    private var reactionTimes = mutableListOf<Int>()
    private var lastStimulusLitTimeMs: Long = 0L

    init {
        val db = AppDatabase.getInstance(application)
        repository = ReactionRepository(db.testSessionDao())
        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

    val uiState: StateFlow<ReactionUiState> = combine(
        repository.sessions,
        controlsState
    ) { sessions, controls ->
        val dashboard = buildDashboardSummary(sessions)
        val progress = buildProgressSummary(sessions, controls.progressPeriod)
        ReactionUiState(
            espConnected = controls.espConnected,
            selectedLevel = controls.selectedLevel,
            testPhase = controls.testPhase,
            activeSession = controls.activeSession,
            lastResult = controls.lastResult,
            progressPeriod = controls.progressPeriod,
            dashboard = dashboard,
            progress = progress
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ReactionUiState()
    )

    fun toggleEspConnection() {
        controlsState.update { it.copy(espConnected = !it.espConnected) }
    }

    fun selectLevel(level: DifficultyLevel) {
        controlsState.update { it.copy(selectedLevel = level) }
    }

    fun setProgressPeriod(period: ProgressPeriod) {
        controlsState.update { it.copy(progressPeriod = period) }
    }

    fun startTest() {
        testJob?.cancel()
        reactionTimes.clear()
        lastStimulusLitTimeMs = System.currentTimeMillis()
        controlsState.update {
            it.copy(
                testPhase = TestPhase.ACTIVE,
                activeSession = ActiveSessionState(
                    timeLeftSeconds = 20,
                    totalSeconds = 20,
                    stimuliCount = 0,
                    maxStimuli = 10,
                    hits = 0,
                    errors = 0,
                    liveReactionMs = null,
                    isLedLit = true
                )
            )
        }

        testJob = viewModelScope.launch {
            var remaining = 20
            while (remaining > 0) {
                delay(1000L)
                remaining -= 1
                val current = controlsState.value.activeSession
                if (remaining % 2 == 0 && current.stimuliCount < current.maxStimuli) {
                    if (controlsState.value.espConnected) {
                        recordStimulus(manualTap = false)
                    } else {
                        // Pulse LED for manual mode
                        lastStimulusLitTimeMs = System.currentTimeMillis()
                        controlsState.update { state ->
                            state.copy(
                                activeSession = state.activeSession.copy(
                                    timeLeftSeconds = remaining,
                                    isLedLit = true
                                )
                            )
                        }
                        continue
                    }
                }
                controlsState.update { state ->
                    state.copy(
                        activeSession = state.activeSession.copy(
                            timeLeftSeconds = remaining,
                            isLedLit = remaining % 2 == 1
                        )
                    )
                }
                if (controlsState.value.activeSession.isLedLit) {
                    lastStimulusLitTimeMs = System.currentTimeMillis()
                }
            }
            finishTest()
        }
    }

    fun registerManualTap() {
        val currentState = controlsState.value
        if (currentState.testPhase != TestPhase.ACTIVE) return
        if (currentState.activeSession.stimuliCount >= currentState.activeSession.maxStimuli) return
        recordStimulus(manualTap = true)
    }

    private fun recordStimulus(manualTap: Boolean) {
        val state = controlsState.value
        val active = state.activeSession
        if (active.stimuliCount >= active.maxStimuli) return

        val level = state.selectedLevel
        val isHit = if (manualTap) {
            true
        } else {
            Random.nextFloat() <= level.hitProbability
        }

        val nextStimuli = active.stimuliCount + 1
        var nextHits = active.hits
        var nextErrors = active.errors
        var nextLiveMs = active.liveReactionMs

        if (isHit) {
            nextHits += 1
            val measuredMs = if (manualTap && lastStimulusLitTimeMs > 0L) {
                val elapsed = (System.currentTimeMillis() - lastStimulusLitTimeMs).toInt()
                elapsed.coerceIn(240, 950)
            } else {
                level.baseReactionMs + Random.nextInt(-50, 90)
            }
            reactionTimes.add(measuredMs)
            nextLiveMs = measuredMs
        } else {
            nextErrors += 1
        }

        lastStimulusLitTimeMs = System.currentTimeMillis()
        controlsState.update {
            it.copy(
                activeSession = it.activeSession.copy(
                    stimuliCount = nextStimuli,
                    hits = nextHits,
                    errors = nextErrors,
                    liveReactionMs = nextLiveMs,
                    isLedLit = false
                )
            )
        }
    }

    fun finishTest() {
        testJob?.cancel()
        val currentState = controlsState.value
        if (currentState.testPhase != TestPhase.ACTIVE) return

        val active = currentState.activeSession
        val avg = if (reactionTimes.isNotEmpty()) {
            reactionTimes.average().roundToInt()
        } else {
            600
        }
        val best = if (reactionTimes.isNotEmpty()) {
            reactionTimes.minOrNull() ?: 540
        } else {
            540
        }
        val total = active.hits + active.errors
        val acc = if (total > 0) {
            ((active.hits.toFloat() / total.toFloat()) * 100f).roundToInt().coerceIn(0, 100)
        } else {
            92
        }

        val completed = CompletedResultState(
            avgMs = avg,
            bestMs = best,
            hits = if (total > 0) active.hits else 9,
            errors = if (total > 0) active.errors else 1,
            accuracyPct = acc,
            level = currentState.selectedLevel
        )

        controlsState.update {
            it.copy(
                testPhase = TestPhase.RESULTS,
                lastResult = completed
            )
        }

        viewModelScope.launch {
            repository.recordSession(
                level = completed.level,
                avgMs = completed.avgMs,
                bestMs = completed.bestMs,
                hits = completed.hits,
                errors = completed.errors,
                accuracyPct = completed.accuracyPct
            )
        }
    }

    fun resetTestSetup() {
        testJob?.cancel()
        controlsState.update {
            it.copy(
                testPhase = TestPhase.SETUP,
                activeSession = ActiveSessionState()
            )
        }
    }

    private fun buildDashboardSummary(sessions: List<TestSessionEntity>): DashboardSummary {
        if (sessions.isEmpty()) return DashboardSummary()
        val latest = sessions.first()
        val weekBaselineMs = sessions.takeLast(7).lastOrNull()?.avgReactionMs ?: 850
        val refBaseline = max(weekBaselineMs, 850)
        val rawImprovement = ((refBaseline - latest.avgReactionMs).toDouble() / refBaseline.toDouble()) * 100.0
        val clampedImprovement = rawImprovement.coerceAtLeast(0.0)
        val formattedImp = "+" + String.format(Locale("es", "ES"), "%.1f", clampedImprovement) + " %"

        val sparkline = sessions.take(5).reversed().map { it.avgReactionMs }
        return DashboardSummary(
            lastReactionMs = latest.avgReactionMs,
            accuracyPct = latest.accuracyPct,
            testsCount = sessions.size,
            improvementPctText = formattedImp,
            recentSummaryText = "Nivel ${latest.level} • ${latest.accuracyPct} % de aciertos",
            sparklineValues = if (sparkline.size >= 2) sparkline else listOf(710, 680, 640, 600)
        )
    }

    private fun buildProgressSummary(
        sessions: List<TestSessionEntity>,
        period: ProgressPeriod
    ): ProgressSummary {
        if (sessions.isEmpty()) return ProgressSummary()
        val latest = sessions.first()

        return if (period == ProgressPeriod.SEMANA) {
            val recentSeven = sessions.take(7).reversed()
            val startMs = recentSeven.firstOrNull()?.avgReactionMs ?: 850
            val endMs = latest.avgReactionMs
            val pct = (((startMs - endMs).toDouble() / max(startMs, 1).toDouble()) * 100.0).coerceAtLeast(0.0)
            val pctText = String.format(Locale("es", "ES"), "%.1f", pct) + " %"
            val avgAcc = recentSeven.map { it.accuracyPct }.average().roundToInt()
            val hits = recentSeven.sumOf { it.hits }
            val errors = recentSeven.sumOf { it.errors }

            val defaultLabels = listOf("Lun", "Mar", "Mié", "Jue", "Vie", "Sáb", "Dom")
            val labels = if (sessions.size <= 14) {
                defaultLabels
            } else {
                recentSeven.mapIndexed { idx, item ->
                    if (idx == recentSeven.lastIndex) "Hoy" else item.dateLabel.take(4)
                }
            }

            ProgressSummary(
                improvementPctText = pctText,
                improvementSubtitle = "De $startMs ms a $endMs ms esta semana",
                chartValues = recentSeven.map { it.avgReactionMs },
                chartLabels = labels,
                totalHits = hits,
                totalErrors = errors,
                averageAccuracyPct = if (sessions.size <= 14) 92 else avgAcc,
                historyItems = sessions.take(6)
            )
        } else {
            val ordered = sessions.reversed()
            val startMs = ordered.firstOrNull()?.avgReactionMs ?: 920
            val endMs = latest.avgReactionMs
            val pct = (((startMs - endMs).toDouble() / max(startMs, 1).toDouble()) * 100.0).coerceAtLeast(0.0)
            val pctText = String.format(Locale("es", "ES"), "%.1f", pct) + " %"

            val chunkSize = max(1, ordered.size / 4)
            val buckets = ordered.chunked(chunkSize).take(4).map { chunk ->
                chunk.map { it.avgReactionMs }.average().roundToInt()
            }
            val finalBuckets = if (buckets.size == 4) {
                buckets.dropLast(1) + endMs
            } else {
                listOf(920, 820, 710, endMs)
            }
            val hits = ordered.sumOf { it.hits }
            val errors = ordered.sumOf { it.errors }
            val avgAcc = if (sessions.size <= 14) 94 else ordered.map { it.accuracyPct }.average().roundToInt()

            ProgressSummary(
                improvementPctText = pctText,
                improvementSubtitle = "De $startMs ms a $endMs ms este mes",
                chartValues = finalBuckets,
                chartLabels = listOf("Sem 1", "Sem 2", "Sem 3", "Sem 4"),
                totalHits = hits,
                totalErrors = errors,
                averageAccuracyPct = avgAcc,
                historyItems = sessions.take(6)
            )
        }
    }

    override fun onCleared() {
        super.onCleared()
        testJob?.cancel()
    }
}
