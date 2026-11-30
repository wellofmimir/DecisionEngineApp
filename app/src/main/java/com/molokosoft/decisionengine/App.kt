package com.molokosoft.decisionengine

import android.app.Application
import android.content.Context
import androidx.work.Configuration
import androidx.work.ListenableWorker
import androidx.work.WorkerFactory
import androidx.work.WorkerParameters
import com.molokosoft.decisionengine.network.SharedHttpClient
import com.molokosoft.decisionengine.network.backend.DecisionEngineClient
import com.molokosoft.decisionengine.notifications.QuoteWorker
import com.molokosoft.decisionengine.notifications.QuoteAlarmScheduler
import com.molokosoft.decisionengine.preferences.SecurePreferences
import com.molokosoft.decisionengine.repositories.ArticleLocalDataSource
import com.molokosoft.decisionengine.repositories.ArticlesRepository
import com.molokosoft.decisionengine.repositories.CredentialStore
import com.molokosoft.decisionengine.repositories.DecisionRepository
import com.molokosoft.decisionengine.repositories.EntitlementRepository
import com.molokosoft.decisionengine.repositories.FeedbackRepository
import com.molokosoft.decisionengine.repositories.QuoteRepository
import com.molokosoft.decisionengine.repositories.QuoteLocalDataSource
import com.molokosoft.decisionengine.repositories.PurchaseRepository
import com.molokosoft.decisionengine.repositories.UserProfileRepository

class App : Application(), Configuration.Provider {
    private val securePreferences by lazy {
        SecurePreferences(this)
    }

    val credentialStore by lazy {
        CredentialStore(securePreferences)
    }

    val decisionEngineClient by lazy {
        DecisionEngineClient(SharedHttpClient.sharedClient).apply {
            setApiKey(credentialStore.getApiKey())
            setInstallationId(credentialStore.getInstallationId())
        }
    }

    val userProfileRepository by lazy {
        UserProfileRepository(securePreferences)
    }

    val entitlementRepository by lazy {
        EntitlementRepository(decisionEngineClient)
    }

    val purchaseRepository by lazy {
        PurchaseRepository(decisionEngineClient, credentialStore)
    }

    val feedbackRepository by lazy {
        FeedbackRepository(decisionEngineClient, securePreferences)
    }

    private val articleLocalDataSource by lazy {
        ArticleLocalDataSource(securePreferences)
    }

    private val quoteLocalDataSource by lazy {
        QuoteLocalDataSource(securePreferences)
    }

    val decisionRepository by lazy {
        DecisionRepository(this, decisionEngineClient)
    }

    val articlesRepository by lazy {
        ArticlesRepository(this, articleLocalDataSource, decisionEngineClient)
    }

    val quoteRepository by lazy {
        QuoteRepository(quoteLocalDataSource, decisionEngineClient)
    }

    fun setApiKey(apiKey: String) {
        credentialStore.setApiKey(apiKey)
        decisionEngineClient.setApiKey(credentialStore.getApiKey())
    }

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(QuoteWorkerFactory(quoteRepository))
            .build()

    override fun onCreate() {
        super.onCreate()
        QuoteAlarmScheduler.schedule(this)
    }
}

private class QuoteWorkerFactory(
    private val quoteRepository: QuoteRepository
) : WorkerFactory() {
    override fun createWorker(
        appContext: Context,
        workerClassName: String,
        workerParameters: WorkerParameters
    ): ListenableWorker? =
        if (workerClassName == QuoteWorker::class.java.name)
            QuoteWorker(appContext, workerParameters, quoteRepository)
        else
            null
}
