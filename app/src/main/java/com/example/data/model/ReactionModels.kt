package com.example.data.model

enum class DifficultyLevel(
    val id: String,
    val displayName: String,
    val description: String,
    val baseReactionMs: Int,
    val hitProbability: Float
) {
    NORMAL(
        id = "normal",
        displayName = "Normal",
        description = "Ritmo tranquilo e intervalos amplios.",
        baseReactionMs = 620,
        hitProbability = 0.90f
    ),
    MEDIO(
        id = "medio",
        displayName = "Medio",
        description = "Velocidad equilibrada para entrenar.",
        baseReactionMs = 560,
        hitProbability = 0.86f
    ),
    DIFICIL(
        id = "dificil",
        displayName = "Difícil",
        description = "Respuestas rápidas y mayor reto.",
        baseReactionMs = 480,
        hitProbability = 0.82f
    )
}

enum class TestPhase {
    SETUP,
    ACTIVE,
    RESULTS
}

enum class ProgressPeriod {
    SEMANA,
    MES
}
