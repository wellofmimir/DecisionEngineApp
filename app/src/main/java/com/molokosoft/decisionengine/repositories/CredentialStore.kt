package com.molokosoft.decisionengine.repositories

import com.molokosoft.decisionengine.preferences.SecurePreferences
import java.util.UUID

class CredentialStore(
    private val securePreferences: SecurePreferences
) {
    init {
        if (securePreferences.installationId().isBlank()) {
            securePreferences.setInstallationId(UUID.randomUUID().toString())
        }
    }

    fun getApiKey(): String = securePreferences.apiKey()

    fun setApiKey(apiKey: String) = securePreferences.setApiKey(apiKey)

    fun getInstallationId(): String = securePreferences.installationId()
}
