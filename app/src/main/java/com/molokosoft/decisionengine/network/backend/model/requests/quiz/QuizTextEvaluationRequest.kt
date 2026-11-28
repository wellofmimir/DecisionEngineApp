package com.molokosoft.decisionengine.network.backend.model.requests.quiz

import com.molokosoft.decisionengine.network.backend.model.dto.quiz.QuizTextEvaluationCriterion
import com.molokosoft.decisionengine.network.backend.model.dto.quiz.QuizTextEvaluationQuestion
import kotlinx.serialization.Serializable

@Serializable
data class QuizTextEvaluationRequest(
    val question: QuizTextEvaluationQuestion,
    val answer: String,
    val criteria: List<QuizTextEvaluationCriterion>
)
