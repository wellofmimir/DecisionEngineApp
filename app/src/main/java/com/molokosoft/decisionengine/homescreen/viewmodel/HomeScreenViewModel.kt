package com.molokosoft.decisionengine.homescreen.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.molokosoft.decisionengine.database.relation.DecisionCompleteRelation
import kotlinx.coroutines.flow.MutableStateFlow
import com.molokosoft.decisionengine.homescreen.viewmodel.model.Article
import com.molokosoft.decisionengine.repositories.ArticlesRepository
import com.molokosoft.decisionengine.repositories.CredentialStore
import com.molokosoft.decisionengine.repositories.DecisionRepository
import com.molokosoft.decisionengine.repositories.QuoteRepository
import com.molokosoft.decisionengine.repositories.UserProfileRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.YearMonth
import java.time.ZoneId

data class HomeDecisionOverview(
    val recentDecisions: List<DecisionCompleteRelation> = emptyList(),
    val averageConfidence: Int = 0,
    val amountOfDecisions: Int = 0,
    val averageOptionsPerDecision: Int = 0
)

class HomeScreenViewModel(
    private val articlesRepository: ArticlesRepository,
    private val decisionRepository: DecisionRepository,
    private val userProfileRepository: UserProfileRepository,
    private val credentialStore: CredentialStore,
    private val quoteRepository: QuoteRepository
) : ViewModel() {

    val restoreKeyInformationSeen =
        userProfileRepository.restoreKeyInformationSeen

    fun setRestoreKeyInformationSeen() {
        userProfileRepository.setRestoreKeyInformationSeen()
    }

    private val _article =
        MutableStateFlow(Article())

    val article =
        _article.asStateFlow()

     val username =
         userProfileRepository.username

    fun setUsername(username: String) {
        userProfileRepository.setUsername(username)
    }

    val decisionOverview: StateFlow<HomeDecisionOverview?> =
        decisionRepository.decisionHistory
            .map { decisions ->
                val zone = ZoneId.systemDefault()
                val decisionsByMonth = decisions.groupBy {
                    Instant.ofEpochMilli(it.decision.createdAt)
                        .atZone(zone)
                        .let(YearMonth::from)
                }

                HomeDecisionOverview(
                    recentDecisions = decisionsByMonth.values.firstOrNull().orEmpty(),
                    averageConfidence = decisions
                        .map { decision -> decision.options.maxOfOrNull { it.option.confidence } ?: 0 }
                        .average()
                        .toInt(),
                    amountOfDecisions = decisions.size,
                    averageOptionsPerDecision = decisions.map { it.options.size }.average().toInt()
                )
            }
            .catch { error ->
                Log.e("DecisionEngine", "Unable to load home decision history", error)
                emit(HomeDecisionOverview())
            }
            .stateIn(
                viewModelScope,
                SharingStarted.Eagerly,
                null
            )

    fun getDailyArticle() {
        viewModelScope.launch {
            val dailyArticle =
                articlesRepository.dailyArticle()

            if (dailyArticle == null)
                return@launch

            _article.update {
                it.copy(
                    title = dailyArticle.title,
                    topic = dailyArticle.topic,
                    readingTimeMinutes = dailyArticle.readingTimeMinutes,
                    summary = dailyArticle.summary,
                    content = dailyArticle.content,
                    takeAwayPoints = dailyArticle.takeAwayPoints
                )
            }

            articlesRepository.setDailyArticleObtained()
        }
    }

    fun motivationalQuote(): Pair<String, String> =
        quoteRepository.motivationalQuote()

    fun apiKey(): String =
        credentialStore.getApiKey()
}
