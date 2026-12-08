package com.molokosoft.decisionengine.premiumfeatures.roadmaptosuccess.calculator

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.molokosoft.decisionengine.premiumfeatures.roadmaptosuccess.calculator.data.financialFoundationCalculatorMission
import com.molokosoft.decisionengine.premiumfeatures.roadmaptosuccess.calculator.model.CalculatorCalculationEngine
import com.molokosoft.decisionengine.premiumfeatures.roadmaptosuccess.calculator.model.CalculatorMissionDefinition
import com.molokosoft.decisionengine.premiumfeatures.roadmaptosuccess.calculator.model.CalculatorMissionUiState
import java.util.Locale

@Preview(name = "Financial foundation", showBackground = true, heightDp = 1100)
@Composable
private fun CalculatorMissionPreview() {
    CalculatorMissionPreviewContent(financialFoundationCalculatorMission)
}

@Preview(name = "Negative monthly buffer", showBackground = true, heightDp = 1100)
@Composable
private fun CalculatorMissionNegativeBudgetPreview() {
    CalculatorMissionPreviewContent(
        mission = financialFoundationCalculatorMission,
        overrides = mapOf("monthly_budget" to "1200")
    )
}

@Preview(name = "Missing input", showBackground = true, heightDp = 1100)
@Composable
private fun CalculatorMissionMissingInputPreview() {
    CalculatorMissionPreviewContent(
        mission = financialFoundationCalculatorMission,
        overrides = mapOf("food" to "")
    )
}

@Composable
private fun CalculatorMissionPreviewContent(
    mission: CalculatorMissionDefinition,
    overrides: Map<String, String> = emptyMap()
) {
    val inputValues = mission.inputs.associate { input ->
        input.id to (overrides[input.id]
            ?: input.initialValue?.let { CalculatorCalculationEngine.formatInputInitial(it) }
            ?: "")
    }
    CalculatorMissionScreen(
        mission = mission,
        state = CalculatorMissionUiState(
            missionId = mission.id,
            inputValues = inputValues,
            evaluation = CalculatorCalculationEngine.calculate(
                mission = mission,
                inputValues = inputValues,
                locale = Locale.getDefault()
            )
        ),
        onInputChanged = { _, _ -> },
        onSaveCalculation = {}
    )
}
