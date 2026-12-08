package com.molokosoft.decisionengine.premiumfeatures.roadmaptosuccess.calculator.model

import androidx.annotation.DrawableRes
import java.math.BigDecimal

data class CalculatorMissionDefinition(
    val id: String,
    val missionNumber: Int,
    val title: String,
    val description: String,
    val calculatorExplanation: String,
    val whyItMatters: String,
    @DrawableRes val iconResource: Int,
    val inputGroups: List<CalculatorInputGroup>,
    val inputs: List<CalculatorInputDefinition>,
    val calculation: CalculatorDefinition,
    val customExpenseConfiguration: CalculatorCustomExpenseConfiguration? = null,
    val sampleDataDisclaimer: String? = null
)

data class CalculatorInputGroup(
    val id: String,
    val title: String,
    val description: String? = null
)

data class CalculatorInputDefinition(
    val id: String,
    val label: String,
    val unit: CalculatorUnit,
    val required: Boolean = true,
    val description: String? = null,
    val placeholder: String? = null,
    val initialValue: BigDecimal? = null,
    val minimum: BigDecimal? = null,
    val maximum: BigDecimal? = null,
    val inputType: CalculatorInputType = CalculatorInputType.DECIMAL,
    val groupId: String? = null
)

data class CalculatorCustomExpenseConfiguration(
    val groupId: String,
    val idPrefix: String,
    val namePrefix: String,
    val addButtonLabel: String,
    val namePlaceholder: String,
    val amountPlaceholder: String,
    val unit: CalculatorUnit,
    val required: Boolean = true,
    val minimum: BigDecimal? = null,
    val maximum: BigDecimal? = null,
    val inputType: CalculatorInputType = CalculatorInputType.DECIMAL
)

data class CalculatorCustomExpense(
    val id: String,
    val name: String,
    val amount: String
)

enum class CalculatorInputType {
    INTEGER,
    DECIMAL
}

data class CalculatorUnit(
    val id: String,
    val symbol: String,
    /** Unit powers used to validate compatible operations. */
    val dimensions: Map<String, Int> = mapOf(id to 1)
)

data class CalculatorDefinition(
    val steps: List<CalculatorStep>,
    val primaryResult: CalculatorResultDefinition,
    val secondaryResults: List<CalculatorResultDefinition> = emptyList(),
    val interpretationRules: List<CalculatorInterpretationRule> = emptyList(),
    val breakdown: CalculatorBreakdownDefinition? = null,
    val budgetBar: CalculatorBudgetBarDefinition? = null
)

data class CalculatorStep(
    val resultId: String,
    val operation: CalculatorOperation,
    val resultUnit: CalculatorUnit,
    val leftValueId: String? = null,
    val rightValueId: String? = null,
    val inputGroupId: String? = null
)

enum class CalculatorOperation {
    ADD,
    SUBTRACT,
    MULTIPLY,
    DIVIDE
}

data class CalculatorResultDefinition(
    val id: String,
    val label: String
)

data class CalculatorBreakdownDefinition(
    val title: String,
    val segmentInputIds: List<String> = emptyList(),
    val segmentInputGroupId: String? = null
)

data class CalculatorBudgetBarDefinition(
    val title: String,
    val availableValueId: String,
    val expensesValueId: String,
    val remainingValueId: String,
    val expensesLabel: String,
    val remainingLabel: String
)

data class CalculatorInterpretationRule(
    val comparison: CalculatorComparison,
    val threshold: BigDecimal,
    val tone: CalculatorResultTone,
    val message: String
)

enum class CalculatorComparison {
    LESS_THAN,
    LESS_THAN_OR_EQUAL,
    EQUAL,
    GREATER_THAN_OR_EQUAL,
    GREATER_THAN
}

enum class CalculatorResultTone {
    NEUTRAL,
    POSITIVE,
    WARNING
}

data class CalculatorMissionUiState(
    val missionId: String? = null,
    val inputValues: Map<String, String> = emptyMap(),
    val customExpenses: List<CalculatorCustomExpense> = emptyList(),
    val evaluation: CalculatorEvaluation = CalculatorEvaluation.NotCalculated,
    val isSaved: Boolean = false
)

sealed class CalculatorEvaluation {
    data object NotCalculated : CalculatorEvaluation()
    data class Ready(
        val values: Map<String, CalculatorValue>,
        val primaryResult: CalculatorResultDefinition,
        val secondaryResults: List<CalculatorResultDefinition>,
        val interpretation: CalculatorInterpretation
    ) : CalculatorEvaluation()

    data class MissingInputs(val inputIds: List<String>) : CalculatorEvaluation()
    data class InvalidInput(val inputId: String, val message: String) : CalculatorEvaluation()
    data class DivisionByZero(val stepId: String) : CalculatorEvaluation()
    data class InvalidConfiguration(val message: String) : CalculatorEvaluation()
}

data class CalculatorValue(
    val amount: BigDecimal,
    val unit: CalculatorUnit
)

data class CalculatorInterpretation(
    val tone: CalculatorResultTone,
    val message: String
)
