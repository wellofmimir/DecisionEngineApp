package com.molokosoft.decisionengine.network.backend.model.responses.quiz

import com.molokosoft.decisionengine.newdecisionscreen.viewmodel.model.QuizTextEvaluation
import kotlinx.serialization.Serializable

@Serializable
data class QuizTextEvaluationResponse(
    val evaluations: QuizTextEvaluationPayload
)
