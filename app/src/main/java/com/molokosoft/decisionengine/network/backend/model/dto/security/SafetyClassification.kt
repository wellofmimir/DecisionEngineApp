package com.molokosoft.decisionengine.network.backend.model.dto.security

import kotlinx.serialization.Serializable

@Serializable
data class SafetyClassification(
    val classification: String,
    val reason: String
)