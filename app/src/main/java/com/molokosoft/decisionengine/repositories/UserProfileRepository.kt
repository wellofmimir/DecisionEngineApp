package com.molokosoft.decisionengine.repositories

import com.molokosoft.decisionengine.preferences.SecurePreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class UserProfileRepository(
    private val securePreferences: SecurePreferences
) {
    private val _username = MutableStateFlow(securePreferences.username())
    val username = _username.asStateFlow()

    private val _ratingInfoDialogSeen = MutableStateFlow(securePreferences.ratingInfoDialogSeen())
    val ratingInfoDialogSeen = _ratingInfoDialogSeen.asStateFlow()

    private val _importanceInfoDialogSeen = MutableStateFlow(securePreferences.importanceInfoDialogSeen())
    val importanceInfoDialogSeen = _importanceInfoDialogSeen.asStateFlow()

    private val _optionInfoDialogSeen = MutableStateFlow(securePreferences.optionInfoDialogSeen())
    val optionInfoDialogSeen = _optionInfoDialogSeen.asStateFlow()

    private val _decisionInfoDialogSeen = MutableStateFlow(securePreferences.decisionInfoDialogSeen())
    val decisionInfoDialogSeen = _decisionInfoDialogSeen.asStateFlow()

    private val _restoreKeyInformationSeen = MutableStateFlow(securePreferences.restoreKeyInformationSeen())
    val restoreKeyInformationSeen = _restoreKeyInformationSeen.asStateFlow()

    fun setUsername(username: String) {
        securePreferences.setUsername(username)
        _username.value = username
    }

    fun setRatingInfoDialogSeen() {
        securePreferences.setRatingInfoDialogSeen()
        _ratingInfoDialogSeen.value = securePreferences.ratingInfoDialogSeen()
    }

    fun setImportanceInfoDialogSeen() {
        securePreferences.setImportanceInfoDialogSeen()
        _importanceInfoDialogSeen.value = securePreferences.importanceInfoDialogSeen()
    }

    fun setOptionInfoDialogSeen() {
        securePreferences.setOptionInfoDialogSeen()
        _optionInfoDialogSeen.value = securePreferences.optionInfoDialogSeen()
    }

    fun setDecisionInfoDialogSeen() {
        securePreferences.setDecisionInfoDialogSeen()
        _decisionInfoDialogSeen.value = securePreferences.decisionInfoDialogSeen()
    }

    fun setRestoreKeyInformationSeen() {
        securePreferences.setRestoreKeyInformationSeen()
        _restoreKeyInformationSeen.value = securePreferences.restoreKeyInformationSeen()
    }
}
