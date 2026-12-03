package com.molokosoft.decisionengine

import com.molokosoft.decisionengine.newdecisionscreen.EnterDecisionScreen

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Intent
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.material3.Checkbox

import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel

import com.molokosoft.decisionengine.theme.DecisionEngineTheme
import com.molokosoft.decisionengine.welcomescreen.WelcomeScreen
import com.molokosoft.decisionengine.AppState.*
import com.molokosoft.decisionengine.newdecisionscreen.viewmodel.NewDecisionViewModel
import com.molokosoft.decisionengine.paywall.PaywallScreen
import com.molokosoft.decisionengine.billing.BillingManager
import com.molokosoft.decisionengine.decisionhistoryscreen.viewmodel.DecisionHistoryViewModel
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.molokosoft.decisionengine.commonuielements.screens.ConnectionErrorScreen
import com.molokosoft.decisionengine.commonuielements.dialogs.ErrorDialog
import com.molokosoft.decisionengine.commonuielements.screens.WaitingScreenWithRotatingLogo
import com.molokosoft.decisionengine.homescreen.dialogs.EnterRestoreKeyDialog
import com.molokosoft.decisionengine.homescreen.viewmodel.HomeScreenViewModel
import com.molokosoft.decisionengine.settingsscreen.viewmodel.SettingsScreenViewModel
import com.molokosoft.decisionengine.welcomescreen.SplashScreen
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch


sealed class AppState {
    data object CheckingAccess : AppState()
    data object Welcome : AppState()
    data object Onboarding : AppState()
    data object Paywall : AppState()
    data object MainApp : AppState()
    data object Splash : AppState()
    data object ConnectionError: AppState()
    data object Waiting : AppState()
}

class MainActivity : ComponentActivity() {

    private val _showMotivationalQuote =
        MutableStateFlow(false)
    val showMotivationalQuote =
        _showMotivationalQuote.asStateFlow()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        handleIntent(intent = intent)
        enableEdgeToEdge()

        WindowCompat.setDecorFitsSystemWindows(window, false)

        val controller =
            WindowCompat.getInsetsController(window, window.decorView)

        controller.hide(WindowInsetsCompat.Type.navigationBars())

        controller.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE

        val app = application as App

        setContent {
            val decisionRepository = app.decisionRepository
            val userProfileRepository = app.userProfileRepository
            val entitlementRepository = app.entitlementRepository
            val purchaseRepository = app.purchaseRepository
            val credentialStore = app.credentialStore
            val feedbackRepository = app.feedbackRepository

            @Suppress("UNCHECKED_CAST")
            val newDecisionViewModel: NewDecisionViewModel = viewModel(
                factory = object : ViewModelProvider.Factory {
                    override fun <T : ViewModel> create(modelClass: Class<T>): T {

                        return NewDecisionViewModel(
                            userProfileRepository = userProfileRepository,
                            entitlementRepository = entitlementRepository,
                            purchaseRepository = purchaseRepository,
                            credentialStore = credentialStore,
                            decisionRepository = decisionRepository,
                            billingManager = BillingManager(applicationContext)
                        ) as T
                    }
                }
            )

            @Suppress("UNCHECKED_CAST")
            val decisionHistoryViewModel: DecisionHistoryViewModel = viewModel(
                factory = object : ViewModelProvider.Factory {
                    override fun <T : ViewModel> create(modelClass: Class<T>): T {

                        return DecisionHistoryViewModel(
                            decisionRepository = decisionRepository
                        ) as T
                    }
                }
            )

            @Suppress("UNCHECKED_CAST")
            val homeScreenViewModel: HomeScreenViewModel = viewModel(
                factory = object : ViewModelProvider.Factory {
                    override fun <T : ViewModel> create(modelClass: Class<T>): T {

                        return HomeScreenViewModel(
                            articlesRepository = app.articlesRepository,
                            decisionRepository = decisionRepository,
                            userProfileRepository = userProfileRepository,
                            credentialStore = credentialStore,
                            quoteRepository = app.quoteRepository
                        ) as T
                    }
                }
            )

            @Suppress("UNCHECKED_CAST")
            val settingsScreenViewModel: SettingsScreenViewModel = viewModel(
                factory = object : ViewModelProvider.Factory {
                    override fun <T : ViewModel> create(modelClass: Class<T>): T {
                        return SettingsScreenViewModel(
                            userProfileRepository = userProfileRepository,
                            entitlementRepository = entitlementRepository,
                            credentialStore = credentialStore,
                            feedbackRepository = feedbackRepository
                        ) as T
                    }
                }
            )

            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(NotificationChannel("motivationalQuote", "motivationalQuote", NotificationManager.IMPORTANCE_HIGH))

            val showQuote by showMotivationalQuote.collectAsState()
            val subscriptionProducts by newDecisionViewModel.subscriptionProducts.collectAsState()

            var appState by remember { mutableStateOf<AppState>(CheckingAccess) }
            var hasAccess by remember { mutableStateOf(false) }
            var hasError by remember { mutableStateOf(false) }
            var showEnterRestoreKeyDialog by remember { mutableStateOf(false) }
            var errorMessage by remember { mutableStateOf("" to "") }
            var connectionErrorReturnState by remember { mutableStateOf<AppState>(Welcome) }
            var isCheckingBackend by remember { mutableStateOf(false) }
            val backendAvailable by newDecisionViewModel.backendAvailable.collectAsStateWithLifecycle()

            LaunchedEffect(isCheckingBackend) {
                if (isCheckingBackend) {
                    appState = Waiting

                    val availabilityCheck = async {
                        newDecisionViewModel.checkBackendAvailability()
                    }

                    delay(2000)

                    appState = if (availabilityCheck.await()) {
                        connectionErrorReturnState
                    } else {
                        ConnectionError
                    }

                    isCheckingBackend = false
                }
            }

            LaunchedEffect(backendAvailable) {
                if (!backendAvailable && !isCheckingBackend) {
                    connectionErrorReturnState = appState
                    appState = ConnectionError
                }
            }

            LaunchedEffect(Unit) {
                newDecisionViewModel.loadProducts()

                app.credentialStore.getApiKey().ifBlank {
                    appState = MainApp
                    return@LaunchedEffect
                }

                newDecisionViewModel.checkAccess(
                    onAccessGranted = {
                        hasAccess = true
                        appState = Splash
                    },
                    onAccessDenied = {
                        hasAccess = false
                        appState = Welcome
                    },
                    onReAccess = {
                        hasAccess = true
                        appState = Splash
                    },
                    onError = {
                        hasAccess = false
                        appState = ConnectionError
                    }
                )
            }

            DecisionEngineTheme {
                when (appState) {
                    CheckingAccess -> SplashScreen(
                        onDone = {}
                    )

                    Splash -> SplashScreen(
                        onDone = {
                            appState = if (hasAccess) {
                                MainApp
                            } else {
                                Welcome
                            }
                        }
                    )

                    Welcome -> WelcomeScreen(
                        onContinueClicked = {
                            appState = Onboarding
                        }
                    )

                    Onboarding -> EnterDecisionScreen(
                        newDecisionViewModel = newDecisionViewModel,
                        productInformation = subscriptionProducts,
                        onBackClicked = {
                            appState = Welcome
                        },
                        onContinueClicked = { errorType, productType  ->
                            lifecycleScope.launch {
                                newDecisionViewModel.finishOnboarding()
                                appState = MainApp
                            }
                        }
                    )

                    Paywall -> PaywallScreen(
                        newDecisionViewModel = newDecisionViewModel,
                        onContinueClicked = { productType, eMail ->

                        },
                        onBackClicked = {

                        },
                        onRestore = {
                            showEnterRestoreKeyDialog = true
                        },
                        productInformation = subscriptionProducts,
                        showRestorage = true
                    )

                    MainApp -> {
                        MainApplication(
                            activity = this,
                            newDecisionViewModel = newDecisionViewModel,
                            decisionHistoryViewModel = decisionHistoryViewModel,
                            homeScreenViewModel = homeScreenViewModel,
                            settingsScreenViewModel = settingsScreenViewModel,
                            showMotivationalQuote = showQuote
                        )
                    }

                    ConnectionError -> {
                        ConnectionErrorScreen(
                            modifier = Modifier
                                .fillMaxHeight(),
                            onAccepted = {
                                isCheckingBackend = true
                            }
                        )
                    }

                    Waiting -> {
                        WaitingScreenWithRotatingLogo(
                            modifier = Modifier
                                .fillMaxHeight(),
                            messageDurationMs = 1250,
                            texts = listOf(
                                "Please Wait..."
                            )
                        )
                    }
                }

                if (hasError) {
                    ErrorDialog(
                        errorTitle = errorMessage.first,
                        errorMessage = errorMessage.second,
                        onDismissRequest = {
                            hasError = false
                        },
                        onAcceptRequest = {
                            hasError = false
                        }
                    )

                    return@DecisionEngineTheme
                }

                if (showEnterRestoreKeyDialog) {
                    EnterRestoreKeyDialog(
                        onDismissRequest = {
                            showEnterRestoreKeyDialog = false
                        },
                        onRestoreKeyEntered = { restoreKey ->
                            showEnterRestoreKeyDialog = false

                            lifecycleScope.launch {

                                val isValid =
                                    entitlementRepository.checkAuthentication(restoreKey)

                                if (isValid) {
                                    app.setApiKey(restoreKey)
                                    newDecisionViewModel.finishRestore()
                                    appState = MainApp
                                } else {
                                    hasError = true
                                    errorMessage = "Unknown Restore-Key" to "Please enter another Restore-Key.\nIf the error sustains, please reach out to our support."
                                    showEnterRestoreKeyDialog = false
                                }
                            }
                        }
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleIntent(intent)
    }

    private fun handleIntent(intent: Intent?) {
        if (intent?.getBooleanExtra("showMotivationalQuote", false) == true) {
            _showMotivationalQuote.value = true
            intent.removeExtra("showMotivationalQuote") //event konsumieren
        }
    }
}
