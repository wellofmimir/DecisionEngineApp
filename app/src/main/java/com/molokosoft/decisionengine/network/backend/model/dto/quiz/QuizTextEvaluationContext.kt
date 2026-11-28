package com.molokosoft.decisionengine.network.backend.model.dto.quiz

import kotlinx.serialization.Serializable

@Serializable
data class QuizTextEvaluationContext(
    val category: String,
    val phase: String,
    val metadata: Map<String, String>
)
