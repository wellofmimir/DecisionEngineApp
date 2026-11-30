package com.molokosoft.decisionengine.repositories

import com.molokosoft.decisionengine.network.backend.DecisionEngineClient
import com.molokosoft.decisionengine.network.backend.model.requests.billing.VerifyPurchaseRequest

class PurchaseRepository(
    private val decisionEngineClient: DecisionEngineClient,
    private val credentialStore: CredentialStore
) {
    suspend fun verifyPurchase(
        purchaseToken: String,
        productId: String,
        apiKey: String?
    ): Boolean {
        val response = decisionEngineClient.verifyPurchase(
            VerifyPurchaseRequest(
                purchaseToken = purchaseToken,
                productId = productId,
                apiKey = apiKey
            )
        ) ?: return false

        credentialStore.setApiKey(response.apiKey)
        decisionEngineClient.setApiKey(credentialStore.getApiKey())
        return true
    }
}
