package com.molokosoft.decisionengine.repositories

import com.molokosoft.decisionengine.preferences.SecurePreferences

class ArticleLocalDataSource(
    private val securePreferences: SecurePreferences
) {
    fun setDailyArticleObtained() =
        securePreferences.setDailyArticleObtained()

    fun dailyArticleObtained(): Boolean =
        securePreferences.dailyArticleObtained()
}
