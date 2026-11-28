package com.molokosoft.decisionengine.network.backend.model.dto.quiz

import kotlinx.serialization.Serializable

@Serializable
data class QuizTextEvaluationCriterionMetadata(
    val category: String,
    val initialWeight: Int,
    val description: String,
    val additionalContext: QuizTextEvaluationCriterionContext
)
