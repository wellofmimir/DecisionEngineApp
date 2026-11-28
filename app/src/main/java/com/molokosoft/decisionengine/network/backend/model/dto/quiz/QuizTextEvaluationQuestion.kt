package com.molokosoft.decisionengine.network.backend.model.dto.quiz

import kotlinx.serialization.Serializable

@Serializable
data class QuizTextEvaluationQuestion(
    val id: String,
    val question: String,
    val additionalContext: QuizTextEvaluationContext
)
