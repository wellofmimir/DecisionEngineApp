package com.molokosoft.decisionengine.network.backend.model.responses.security

import com.molokosoft.decisionengine.network.backend.model.dto.security.SafetyClassification
import kotlinx.serialization.Serializable

@Serializable
data class SafetyClassificationResponse(
    val safetyClassification: SafetyClassification
)
