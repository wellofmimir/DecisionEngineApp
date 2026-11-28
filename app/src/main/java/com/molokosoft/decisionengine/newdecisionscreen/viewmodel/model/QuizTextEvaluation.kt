package com.molokosoft.decisionengine.newdecisionscreen.viewmodel.model

import kotlinx.serialization.Serializable

@Serializable
data class QuizTextEvaluation(
    val criterionId: String,
    val delta: Int
)