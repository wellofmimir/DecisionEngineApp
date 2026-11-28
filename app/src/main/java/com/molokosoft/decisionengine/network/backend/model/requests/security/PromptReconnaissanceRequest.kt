package com.molokosoft.decisionengine.network.backend.model.requests.security

import kotlinx.serialization.Serializable

@Serializable
data class PromptReconnaissanceRequest(
    val prompt: String
)
