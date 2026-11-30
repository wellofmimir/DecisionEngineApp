package com.molokosoft.decisionengine.settingsscreen.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.molokosoft.decisionengine.repositories.CredentialStore
import com.molokosoft.decisionengine.repositories.EntitlementRepository
import com.molokosoft.decisionengine.repositories.FeedbackRepository
import com.molokosoft.decisionengine.repositories.UserProfileRepository
import kotlinx.coroutines.flow.MutableStateFlow

import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch


class SettingsScreenViewModel(
    private val userProfileRepository: UserProfileRepository,
    private val entitlementRepository: EntitlementRepository,
    private val credentialStore: CredentialStore,
    private val feedbackRepository: FeedbackRepository
) : ViewModel() {

    val username =
        userProfileRepository.username

    private val _decisionsLeft =
        MutableStateFlow("")

    val decisionsLeft =
        _decisionsLeft.asStateFlow()

    fun setUsername(username: String) {
        userProfileRepository.setUsername(username)
    }

    fun saveFeedback(feedback: String) {
        viewModelScope.launch {
            feedbackRepository.sendFeedback(feedback)
            feedbackRepository.setFeedbackLimitReached()
        }
    }

    fun feedbackLimitReached(): Boolean {
        return feedbackRepository.feedbackLimitReached()
    }

    fun resetFeedbackLimitReached() {
        return feedbackRepository.resetFeedbackLimitReached()
    }

    fun getDecisionsLeft() {
        viewModelScope.launch {
            _decisionsLeft.value =
                entitlementRepository.decisionsLeft()
        }
    }

    fun apiKey(): String {
        return credentialStore.getApiKey()
    }
}
