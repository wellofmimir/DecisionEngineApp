package com.molokosoft.decisionengine.repositories

import com.molokosoft.decisionengine.network.backend.DecisionEngineClient

class EntitlementRepository(
    private val decisionEngineClient: DecisionEngineClient
) {
    suspend fun getAccessStatus(): Int? =
        decisionEngineClient.getRemainingUsages()?.accessStatus?.remainingUsages

    suspend fun decisionsLeft(): String =
        getAccessStatus()?.toString().orEmpty()

    suspend fun checkAvailability(): Boolean =
        decisionEngineClient.getHealth() != null

    suspend fun checkAuthentication(apiKey: String): Boolean =
        decisionEngineClient.getAuthenticatedHealth(apiKey) != null
}
