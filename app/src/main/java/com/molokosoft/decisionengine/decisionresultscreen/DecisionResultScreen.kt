package com.molokosoft.decisionengine.decisionresultscreen

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

import com.molokosoft.decisionengine.decisionresultscreen.screens.RecommendedChoiceScreen
import com.molokosoft.decisionengine.decisionresultscreen.DecisionResultScreen.*
import com.molokosoft.decisionengine.decisionresultscreen.screens.FullDecisionOverviewScreen
import com.molokosoft.decisionengine.decisionresultscreen.screens.ReversibilityAnalysisScreen
import com.molokosoft.decisionengine.decisionresultscreen.screens.ScoreBreakdownScreen
import com.molokosoft.decisionengine.repositories.model.OptionAnalysis
import com.molokosoft.decisionengine.network.backend.model.dto.decision.DecisionAnalysisResult
import com.molokosoft.decisionengine.decisionresultscreen.screens.OptionComparisonScreen
import com.molokosoft.decisionengine.commonuielements.screens.WaitingScreenWithRotatingLogo
import kotlinx.coroutines.delay

sealed class DecisionResultScreen {
    data object CalculatingRecommendation : DecisionResultScreen()
    data object RecommendedDecision : DecisionResultScreen()
    data object ScoreBreakdown : DecisionResultScreen()

    data object OptionComparison : DecisionResultScreen()

    data object ReversibilityAnalysis : DecisionResultScreen()

    data object Summary : DecisionResultScreen()
}

fun DecisionResultScreen.next(): DecisionResultScreen =
    when (this) {
        CalculatingRecommendation -> RecommendedDecision
        RecommendedDecision -> ScoreBreakdown
        ScoreBreakdown -> OptionComparison
        OptionComparison -> ReversibilityAnalysis
        ReversibilityAnalysis -> Summary
        Summary -> RecommendedDecision
    }

@Composable
fun DecisionResultScreen(
    modifier: Modifier = Modifier,
    optionAnalyses: List<OptionAnalysis>,
    decisionAnalysisResult: DecisionAnalysisResult?,
    onContinueClicked: () -> Unit
){
    var currentScreen by remember {
        mutableStateOf<DecisionResultScreen>(CalculatingRecommendation)
    }

    LaunchedEffect(currentScreen) {
        if (currentScreen == CalculatingRecommendation) {
            delay(5000)
            currentScreen = RecommendedDecision
        }
    }

    when (currentScreen) {
        CalculatingRecommendation -> WaitingScreenWithRotatingLogo(
            modifier = modifier,
            messageDurationMs = 2500,
            texts = listOf(
                "Weighing your priorities against each option...",
                "Calculating which choice best fits your decision..."
            )
        )

        RecommendedDecision -> RecommendedChoiceScreen(
            modifier = modifier,
            optionAnalyses = optionAnalyses,
            onContinueButtonText = "See Option Breakdown",
            onContinueClicked = {
                currentScreen = OptionComparison
            }
        )

        ScoreBreakdown -> ScoreBreakdownScreen(
            modifier = modifier,
            optionAnalyses = optionAnalyses,
            decisionAnalysisResult = decisionAnalysisResult,
            onContinueButtonText = "See Option Breakdown",
            onContinueClicked = {
                currentScreen = currentScreen.next()
            }
        )

        OptionComparison ->
            OptionComparisonScreen(
                modifier = modifier,
                optionAnalyses = optionAnalyses,
                onContinueClicked = {
                    onContinueClicked()
                },
                onBackClicked = {
                    currentScreen = RecommendedDecision
                },
                onContinueButtonText = "Finish"
        )

        ReversibilityAnalysis -> ReversibilityAnalysisScreen(
            modifier = modifier,
            decisionAnalysisResult = decisionAnalysisResult,
            optionAnalyses = optionAnalyses,
            onContinueClicked = {
                currentScreen = currentScreen.next()
            }
        )

        Summary -> FullDecisionOverviewScreen(
            modifier = modifier,
            decisionAnalysisResult = decisionAnalysisResult,
            onContinueClicked = {
                onContinueClicked()
            }
        )
    }
}
