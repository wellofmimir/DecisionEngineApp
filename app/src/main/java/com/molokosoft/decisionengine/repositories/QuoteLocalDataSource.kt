package com.molokosoft.decisionengine.repositories

import com.molokosoft.decisionengine.preferences.SecurePreferences

class QuoteLocalDataSource(
    private val securePreferences: SecurePreferences
) {
    fun saveMotivationalQuote(quote: String, person: String) =
        securePreferences.saveMotivationalQuote(quote, person)

    fun motivationalQuote(): Pair<String, String> =
        securePreferences.motivationalQuote()
}
