package com.molokosoft.decisionengine.paywall

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.molokosoft.decisionengine.billing.model.SubscriptionProduct

import com.molokosoft.decisionengine.commonuielements.dialogs.ErrorDialog
import com.molokosoft.decisionengine.commonclasses.EMail

import com.molokosoft.decisionengine.paywall.one.FeaturesScreen
import com.molokosoft.decisionengine.commonclasses.ProductTypes
import com.molokosoft.decisionengine.commonuielements.screens.WaitingScreen
import com.molokosoft.decisionengine.commonuielements.screens.WaitingScreenWithRotatingLogo
import com.molokosoft.decisionengine.newdecisionscreen.viewmodel.NewDecisionViewModel
import com.molokosoft.decisionengine.paywall.common.SubscriptionInformationDialog
import com.molokosoft.decisionengine.paywall.one.OfferTilesScreen

sealed class Paywall {
    data object Features : Paywall()
    data object OfferTiles : Paywall()
}


@Composable
fun PaywallScreen(
    modifier: Modifier = Modifier,
    newDecisionViewModel: NewDecisionViewModel,
    productInformation: List<SubscriptionProduct>,
    onContinueClicked: (subscriptionType: ProductTypes, eMail: EMail?) -> Unit,
    onBackClicked: () -> Unit,
    onRestore: () -> Unit,
    showOnlyOffer: Boolean = false,
    showRestorage: Boolean = false
){
    var currentScreen by remember {
        mutableStateOf(if (showOnlyOffer)
            Paywall.OfferTiles
        else
            Paywall.Features)
    }

    var hasError by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("" to "") }

    var showSubscriptionInformation by remember { mutableStateOf(false) }
    var subscriptionType: ProductTypes by remember { mutableStateOf(ProductTypes.Undefined) }

    var price by remember { mutableStateOf("") }
    val products by newDecisionViewModel.subscriptionProducts.collectAsState()

    when (currentScreen) {
        Paywall.Features -> FeaturesScreen(
            modifier = modifier,
            onContinueClicked = {
                currentScreen = Paywall.OfferTiles
            },
            onDeclineClicked = {
                onBackClicked()
            }
        )

        Paywall.OfferTiles -> OfferTilesScreen(
            modifier = modifier,
            productInformation = productInformation,
            onContinueClicked = { chosenSubscription ->
                price = products.find {
                    it.productId == chosenSubscription.value
                }?.formattedPrice ?: ""

                showSubscriptionInformation = true
                subscriptionType = chosenSubscription
            },
            onBackClicked = onBackClicked,
            onRestore = {
                onRestore()
            },
            onDeclineClicked = {
                onBackClicked()
            },
            showBackButton = showOnlyOffer,
            showRestorageButton = showRestorage
        )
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

        return
    }

    if (showSubscriptionInformation) {
        SubscriptionInformationDialog(
            subscriptionType = subscriptionType,
            price = price,
            onDismissRequest = {
                showSubscriptionInformation = false
            },
            onAcceptedOffer = {
                showSubscriptionInformation = false
                onContinueClicked(subscriptionType, null)
            }
        )

        return
    }
}
