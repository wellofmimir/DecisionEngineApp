package com.molokosoft.decisionengine.network.backend.model.responses.security

import com.molokosoft.decisionengine.network.backend.model.dto.security.PromptReconnaissanceResult
import kotlinx.serialization.Serializable

@Serializable
data class PromptReconnaissanceResponse(
    val result: PromptReconnaissanceResult
)
