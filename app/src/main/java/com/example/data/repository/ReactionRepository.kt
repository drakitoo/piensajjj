package com.example.data.repository

import com.example.data.local.TestSessionDao
import com.example.data.local.TestSessionEntity
import com.example.data.model.DifficultyLevel
import kotlinx.coroutines.flow.Flow

class ReactionRepository(private val dao: TestSessionDao) {
    val sessions: Flow<List<TestSessionEntity>> = dao.observeAllSessions()

    suspend fun ensureSeeded() {
        if (dao.countSessions() > 0) return
        val now = System.currentTimeMillis()
        val dayMs = 86_400_000L

        // 14 baseline sessions matching the Stitch initial state (latest = 600 ms, 92 %, +29.4 % week improvement)
        val initialSessions = listOf(
            TestSessionEntity(
                timestampMillis = now - 29 * dayMs,
                dateLabel = "Sem 1",
                level = "Normal",
                avgReactionMs = 920,
                bestReactionMs = 860,
                hits = 16,
                errors = 4,
                accuracyPct = 80
            ),
            TestSessionEntity(
                timestampMillis = now - 25 * dayMs,
                dateLabel = "Sem 1",
                level = "Normal",
                avgReactionMs = 900,
                bestReactionMs = 840,
                hits = 17,
                errors = 3,
                accuracyPct = 85
            ),
            TestSessionEntity(
                timestampMillis = now - 21 * dayMs,
                dateLabel = "Sem 2",
                level = "Normal",
                avgReactionMs = 870,
                bestReactionMs = 805,
                hits = 17,
                errors = 3,
                accuracyPct = 85
            ),
            TestSessionEntity(
                timestampMillis = now - 18 * dayMs,
                dateLabel = "Sem 2",
                level = "Normal",
                avgReactionMs = 850,
                bestReactionMs = 790,
                hits = 18,
                errors = 2,
                accuracyPct = 90
            ),
            TestSessionEntity(
                timestampMillis = now - 14 * dayMs,
                dateLabel = "Sem 3",
                level = "Medio",
                avgReactionMs = 820,
                bestReactionMs = 760,
                hits = 18,
                errors = 2,
                accuracyPct = 90
            ),
            TestSessionEntity(
                timestampMillis = now - 11 * dayMs,
                dateLabel = "Sem 3",
                level = "Normal",
                avgReactionMs = 800,
                bestReactionMs = 740,
                hits = 18,
                errors = 2,
                accuracyPct = 90
            ),
            TestSessionEntity(
                timestampMillis = now - 8 * dayMs,
                dateLabel = "Sem 3",
                level = "Medio",
                avgReactionMs = 780,
                bestReactionMs = 710,
                hits = 18,
                errors = 2,
                accuracyPct = 90
            ),
            TestSessionEntity(
                timestampMillis = now - 6 * dayMs,
                dateLabel = "Lun",
                level = "Normal",
                avgReactionMs = 850,
                bestReactionMs = 780,
                hits = 8,
                errors = 2,
                accuracyPct = 84
            ),
            TestSessionEntity(
                timestampMillis = now - 5 * dayMs,
                dateLabel = "Mar",
                level = "Normal",
                avgReactionMs = 790,
                bestReactionMs = 720,
                hits = 9,
                errors = 1,
                accuracyPct = 88
            ),
            TestSessionEntity(
                timestampMillis = now - 4 * dayMs,
                dateLabel = "Mié",
                level = "Normal",
                avgReactionMs = 740,
                bestReactionMs = 680,
                hits = 9,
                errors = 1,
                accuracyPct = 90
            ),
            TestSessionEntity(
                timestampMillis = now - 3 * dayMs,
                dateLabel = "Jue",
                level = "Normal",
                avgReactionMs = 710,
                bestReactionMs = 640,
                hits = 9,
                errors = 1,
                accuracyPct = 87
            ),
            TestSessionEntity(
                timestampMillis = now - 2 * dayMs,
                dateLabel = "Hace 2 días",
                level = "Normal",
                avgReactionMs = 680,
                bestReactionMs = 610,
                hits = 9,
                errors = 1,
                accuracyPct = 89
            ),
            TestSessionEntity(
                timestampMillis = now - 1 * dayMs,
                dateLabel = "Ayer",
                level = "Medio",
                avgReactionMs = 640,
                bestReactionMs = 570,
                hits = 9,
                errors = 1,
                accuracyPct = 90
            ),
            TestSessionEntity(
                timestampMillis = now - 3_600_000L,
                dateLabel = "Hoy",
                level = "Normal",
                avgReactionMs = 600,
                bestReactionMs = 520,
                hits = 9,
                errors = 1,
                accuracyPct = 92
            )
        )
        dao.insertAll(initialSessions)
    }

    suspend fun recordSession(
        level: DifficultyLevel,
        avgMs: Int,
        bestMs: Int,
        hits: Int,
        errors: Int,
        accuracyPct: Int
    ) {
        val entity = TestSessionEntity(
            timestampMillis = System.currentTimeMillis(),
            dateLabel = "Reciente",
            level = level.displayName,
            avgReactionMs = avgMs,
            bestReactionMs = bestMs,
            hits = hits,
            errors = errors,
            accuracyPct = accuracyPct
        )
        dao.insertSession(entity)
    }
}
