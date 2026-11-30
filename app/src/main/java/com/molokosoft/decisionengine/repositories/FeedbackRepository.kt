package com.molokosoft.decisionengine.repositories

import com.molokosoft.decisionengine.network.backend.DecisionEngineClient
import com.molokosoft.decisionengine.preferences.SecurePreferences

class FeedbackRepository(
    private val decisionEngineClient: DecisionEngineClient,
    private val securePreferences: SecurePreferences
) {
    suspend fun sendFeedback(feedback: String): Boolean =
        decisionEngineClient.sendFeedback(feedback)

    fun feedbackLimitReached(): Boolean =
        securePreferences.feedbackLimitReached()

    fun setFeedbackLimitReached() =
        securePreferences.setFeedbackLimitReached()

    fun resetFeedbackLimitReached() =
        securePreferences.resetFeedbackLimitReached()
}
