package com.molokosoft.decisionengine.paywall.one

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.verticalScroll
import com.molokosoft.decisionengine.billing.model.SubscriptionProduct
import com.molokosoft.decisionengine.commonclasses.ProductTypes
import com.molokosoft.decisionengine.commonuielements.DecisionEngineLogo
import com.molokosoft.decisionengine.paywall.offers.OfferCardFifteenDecisions
import com.molokosoft.decisionengine.theme.DecisionBlue
import com.molokosoft.decisionengine.theme.LocalAppTypography


@Composable
fun OfferTilesScreen(
    modifier: Modifier = Modifier,
    productInformation: List<SubscriptionProduct>,
    onContinueClicked: (offerType: ProductTypes) -> Unit,
    onBackClicked: () -> Unit,
    onRestore: () -> Unit,
    onDeclineClicked: () -> Unit,
    showBackButton: Boolean = false,
    showRestorageButton: Boolean = false
){
    val typography = LocalAppTypography.current
    val starterProduct = productInformation.firstOrNull {
        it.productId == ProductTypes.Usages5.value
    }
    val regularProduct = productInformation.firstOrNull {
        it.productId == ProductTypes.Usages15.value
    }
    val extendedProduct = productInformation.firstOrNull {
        it.productId == ProductTypes.Usages50.value
    }

    Column(
        modifier = modifier
            .background(
                color = Color.White
            )
            .fillMaxSize(),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.CenterHorizontally
    ){
        DecisionEngineLogo()
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Text(
                text = buildAnnotatedString {
                    withStyle(
                        style = SpanStyle(
                            fontSize = typography.titleLarge.fontSize * 1.5f,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.Black
                        )
                    ) {
                        append("Decision")
                    }

                    withStyle(
                        style = SpanStyle(
                            fontSize = typography.titleLarge.fontSize * 1.5f,
                            fontWeight = FontWeight.SemiBold,
                            color = DecisionBlue
                        )
                    ) {
                        append("Engine")
                    }
                },
                textAlign = TextAlign.Center
            )

            Spacer(
                modifier = Modifier
                    .height(8.dp)
            )

            Text(
                text = "We handle the analysis",
                textAlign = TextAlign.Center,
                fontSize = typography.titleMedium.fontSize,
                color = Color.Black
            )

            Text(
                text = buildAnnotatedString {
                    append("so you can ")

                    withStyle(
                        style = SpanStyle(
                            fontWeight = FontWeight.Bold,
                            color = DecisionBlue
                        )
                    ) {
                        append("focus on action.")
                    }
                },
                textAlign = TextAlign.Center,
                fontSize = typography.titleMedium.fontSize,
                color = Color.Black
            )

            Spacer(
                modifier = Modifier
                    .height(48.dp)
            )

            Column {
                if (starterProduct != null) {
                    OfferCardFifteenDecisions(
                        price = starterProduct.formattedPrice,
                        offerText = "One-time payment.",
                        offerMarketingText = "5 analyses.\nA simple way to get started.",
                        modifier = Modifier
                            .clickable {
                                onContinueClicked(ProductTypes.Usages5)
                            }
                    )

                    Spacer(
                        modifier = Modifier
                            .height(4.dp)
                    )
                }

                if (regularProduct != null) {
                    if (starterProduct != null) {
                        Spacer(Modifier.height(4.dp))
                    }

                    OfferCardFifteenDecisions(
                        price = regularProduct.formattedPrice,
                        offerText = "One-time payment.",
                        offerMarketingText = "15 analyses.\nUse them whenever you need.",
                        modifier = Modifier
                            .clickable {
                                onContinueClicked(ProductTypes.Usages15)
                            }
                    )
                }

                if (extendedProduct != null) {
                    Spacer(Modifier.height(4.dp))

                    OfferCardFifteenDecisions(
                        price = extendedProduct.formattedPrice,
                        offerText = "One-time payment.",
                        offerMarketingText = "50 analyses.\nFor the decisions ahead.",
                        modifier = Modifier
                            .clickable {
                                onContinueClicked(ProductTypes.Usages50)
                            }
                    )
                }

            }

            if (showRestorageButton) {
                Spacer(
                    modifier = Modifier
                        .height(32.dp)
                )

                Text(
                    text = "I have a Restore Key",
                    textAlign = TextAlign.Center,
                    color = Color.Black,
                    fontSize = typography.titleSmall.fontSize,
                    textDecoration = TextDecoration.Companion.Underline,
                    modifier = Modifier
                        .clickable {
                            onRestore()
                        }
                )
            }

            Spacer(
                modifier = Modifier
                    .weight(1f)
            )

            Text(
                text = "No, Thanks",
                textAlign = TextAlign.Center,
                color = Color.Black,
                fontSize = typography.titleSmall.fontSize,
                textDecoration = TextDecoration.Companion.Underline,
                modifier = Modifier
                    .clickable {
                        onDeclineClicked()
                    }
            )

            Spacer(
                modifier = Modifier
                    .height(16.dp)
            )

            if (showBackButton) {
                Text(
                    text = "Back",
                    textAlign = TextAlign.Center,
                    color = Color.Black,
                    fontSize = typography.titleSmall.fontSize,
                    textDecoration = TextDecoration.Companion.Underline,
                    modifier = Modifier
                        .clickable {
                            onBackClicked()
                        }
                )

                Spacer(
                    modifier = Modifier
                        .height(16.dp)
                )
            }
        }
    }
}
