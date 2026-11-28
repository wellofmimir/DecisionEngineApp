package com.molokosoft.decisionengine.network.backend.model.dto.quiz

import kotlinx.serialization.Serializable

@Serializable
data class QuizTextEvaluationCriterion(
    val criterionId: String,
    val positiveSignals: List<String>,
    val negativeSignals: List<String>,
    val metadata: QuizTextEvaluationCriterionMetadata
)
