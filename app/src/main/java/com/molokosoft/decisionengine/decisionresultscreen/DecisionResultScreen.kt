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
import com.molokosoft.decisionengine.premiumfeatures.roadmaptosuccess.RoadmapWelcomeScreen
import com.molokosoft.decisionengine.premiumfeatures.roadmaptosuccess.checklist.ChecklistMissionRoute
import com.molokosoft.decisionengine.premiumfeatures.roadmaptosuccess.checklist.data.universityAdmissionChecklistMission
import com.molokosoft.decisionengine.premiumfeatures.roadmaptosuccess.calculator.CalculatorMissionRoute
import com.molokosoft.decisionengine.premiumfeatures.roadmaptosuccess.calculator.data.financialFoundationCalculatorMission
import kotlinx.coroutines.delay

sealed class DecisionResultScreen {
    data object RecommendedDecision : DecisionResultScreen()
    data object ScoreBreakdown : DecisionResultScreen()

    data object OptionComparison : DecisionResultScreen()

    data object RoadmapWelcome : DecisionResultScreen()
    data object CalculatorMission : DecisionResultScreen()

    data object ChecklistMission : DecisionResultScreen()

    data object ReversibilityAnalysis : DecisionResultScreen()

    data object Summary : DecisionResultScreen()
}

@Composable
fun DecisionResultScreen(
    modifier: Modifier = Modifier,
    optionAnalyses: List<OptionAnalysis>,
    decisionAnalysisResult: DecisionAnalysisResult?,
    onContinueClicked: () -> Unit
){
    var currentScreen by remember { mutableStateOf<DecisionResultScreen>(RecommendedDecision) }

    when (currentScreen) {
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
            }
        )

        OptionComparison ->
            OptionComparisonScreen(
                modifier = modifier,
                decisionAnalysisResult = decisionAnalysisResult,
                optionAnalyses = optionAnalyses,
                onContinueClicked = {
                    currentScreen = RoadmapWelcome
                },
                onContinueButtonText = "Go to Roadmap"
        )

        RoadmapWelcome -> RoadmapWelcomeScreen(
            modifier = modifier,
            onContinueClicked = {
                currentScreen = CalculatorMission
            }
        )

        CalculatorMission -> CalculatorMissionRoute(
            mission = financialFoundationCalculatorMission,
            modifier = modifier,
            onContinueAfterCompletion = {
                currentScreen = ChecklistMission
            }
        )

        ChecklistMission -> ChecklistMissionRoute(
            mission = universityAdmissionChecklistMission,
            modifier = modifier,
            onContinueAfterCompletion = onContinueClicked
        )

        ReversibilityAnalysis -> ReversibilityAnalysisScreen(
            modifier = modifier,
            decisionAnalysisResult = decisionAnalysisResult,
            optionAnalyses = optionAnalyses,
            onContinueClicked = {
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
