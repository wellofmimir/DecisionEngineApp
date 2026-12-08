package com.molokosoft.decisionengine.premiumfeatures.roadmaptosuccess.calculator.model

import java.math.BigDecimal
import java.math.MathContext
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.text.ParsePosition
import java.util.Locale

/** Evaluates only the explicitly configured, validated operations in a mission definition. */
object CalculatorCalculationEngine {
    fun calculate(
        mission: CalculatorMissionDefinition,
        inputValues: Map<String, String>,
        customExpenses: List<CalculatorCustomExpense> = emptyList(),
        locale: Locale = Locale.getDefault()
    ): CalculatorEvaluation {
        val customExpenseConfiguration = mission.customExpenseConfiguration
        if (customExpenses.isNotEmpty() && customExpenseConfiguration == null) {
            return CalculatorEvaluation.InvalidConfiguration("This mission does not allow custom expenses.")
        }
        val customInputs = customExpenses.map { expense ->
            val configuration = customExpenseConfiguration
                ?: return CalculatorEvaluation.InvalidConfiguration("Custom expense setup is missing.")
            if (!expense.id.startsWith("${configuration.idPrefix}_")) {
                return CalculatorEvaluation.InvalidConfiguration("A custom expense has an invalid id.")
            }
            CalculatorInputDefinition(
                id = expense.id,
                label = expense.name.ifBlank { configuration.namePrefix },
                unit = configuration.unit,
                required = configuration.required,
                placeholder = configuration.amountPlaceholder,
                minimum = configuration.minimum,
                maximum = configuration.maximum,
                inputType = configuration.inputType,
                groupId = configuration.groupId
            )
        }
        val effectiveMission = mission.copy(inputs = mission.inputs + customInputs)
        val allInputValues = inputValues + customExpenses.associate { it.id to it.amount }

        validateDefinition(effectiveMission)?.let {
            return CalculatorEvaluation.InvalidConfiguration(it)
        }

        val values = mutableMapOf<String, CalculatorValue>()
        val missingRequired = mutableListOf<String>()

        effectiveMission.inputs.forEach { input ->
            val rawValue = allInputValues[input.id].orEmpty().trim()
            if (rawValue.isEmpty()) {
                if (input.required) missingRequired += input.id
                return@forEach
            }

            val amount = parseLocalizedDecimal(rawValue, locale)
                ?: return CalculatorEvaluation.InvalidInput(
                    input.id,
                    "Enter a valid number using your device's number format."
                )

            if (input.inputType == CalculatorInputType.INTEGER &&
                amount.stripTrailingZeros().scale() > 0
            ) {
                return CalculatorEvaluation.InvalidInput(input.id, "Enter a whole number.")
            }
            if (input.minimum != null && amount < input.minimum) {
                return CalculatorEvaluation.InvalidInput(
                    input.id,
                    "The value must be at least ${formatAmount(input.minimum, locale)} ${input.unit.symbol}."
                )
            }
            if (input.maximum != null && amount > input.maximum) {
                return CalculatorEvaluation.InvalidInput(
                    input.id,
                    "The value must be at most ${formatAmount(input.maximum, locale)} ${input.unit.symbol}."
                )
            }

            values[input.id] = CalculatorValue(amount, input.unit)
        }

        if (missingRequired.isNotEmpty()) {
            return CalculatorEvaluation.MissingInputs(missingRequired)
        }

        effectiveMission.calculation.steps.forEach { step ->
            val operandIds = stepOperandIds(effectiveMission, step)
            val operands = operandIds.mapNotNull { values[it] }
            if (operands.size != operandIds.size) {
                return CalculatorEvaluation.MissingInputs(
                    operandIds.filter { it !in values && it in effectiveMission.inputs.map(CalculatorInputDefinition::id) }
                )
            }

            val result = when (step.operation) {
                CalculatorOperation.ADD -> operands.drop(1).fold(operands.first().amount) { total, operand ->
                    total.add(operand.amount)
                }
                CalculatorOperation.SUBTRACT -> operands.first().amount.subtract(operands[1].amount)
                CalculatorOperation.MULTIPLY -> operands.first().amount.multiply(
                    operands[1].amount,
                    MathContext.DECIMAL128
                )
                CalculatorOperation.DIVIDE -> {
                    if (operands[1].amount.compareTo(BigDecimal.ZERO) == 0) {
                        return CalculatorEvaluation.DivisionByZero(step.resultId)
                    }
                    operands.first().amount.divide(operands[1].amount, MathContext.DECIMAL128)
                }
            }
            values[step.resultId] = CalculatorValue(result, step.resultUnit)
        }

        val primaryValue = values[effectiveMission.calculation.primaryResult.id]
            ?: return CalculatorEvaluation.InvalidConfiguration("The primary result was not produced.")
        val interpretation = effectiveMission.calculation.interpretationRules.firstOrNull { rule ->
            rule.matches(primaryValue.amount)
        }?.let { CalculatorInterpretation(it.tone, it.message) }
            ?: CalculatorInterpretation(CalculatorResultTone.NEUTRAL, "Calculation complete.")

        return CalculatorEvaluation.Ready(
            values = values,
            primaryResult = effectiveMission.calculation.primaryResult,
            secondaryResults = effectiveMission.calculation.secondaryResults,
            interpretation = interpretation
        )
    }

    fun formatInputInitial(value: BigDecimal, locale: Locale = Locale.getDefault()): String {
        val format = DecimalFormat("0.################", DecimalFormatSymbols.getInstance(locale)).apply {
            isGroupingUsed = false
            maximumFractionDigits = 16
        }
        return format.format(value)
    }

    fun formatAmount(
        value: BigDecimal,
        locale: Locale = Locale.getDefault(),
        maximumFractionDigits: Int = 2
    ): String {
        val format = DecimalFormat("#,##0.################", DecimalFormatSymbols.getInstance(locale)).apply {
            isGroupingUsed = true
            this.maximumFractionDigits = maximumFractionDigits.coerceIn(0, 16)
            minimumFractionDigits = 0
        }
        return format.format(value)
    }

    private fun parseLocalizedDecimal(value: String, locale: Locale): BigDecimal? {
        val format = DecimalFormat.getNumberInstance(locale) as? DecimalFormat ?: return null
        format.isParseBigDecimal = true
        format.isGroupingUsed = true
        val parsePosition = ParsePosition(0)
        val parsed = format.parse(value, parsePosition) as? BigDecimal ?: return null
        return parsed.takeIf { parsePosition.index == value.length && parsePosition.errorIndex < 0 }
    }

    private fun validateDefinition(mission: CalculatorMissionDefinition): String? {
        if (mission.id.isBlank() || mission.title.isBlank()) return "The mission needs an id and title."
        if (mission.inputs.isEmpty()) return "The mission needs at least one input."

        val inputIds = mission.inputs.map { it.id }
        if (inputIds.any(String::isBlank) || inputIds.distinct().size != inputIds.size) {
            return "Input ids must be non-empty and unique."
        }
        val groupIds = mission.inputGroups.map { it.id }
        if (groupIds.any(String::isBlank) || groupIds.distinct().size != groupIds.size) {
            return "Input group ids must be non-empty and unique."
        }
        mission.customExpenseConfiguration?.let { configuration ->
            if (configuration.groupId !in groupIds || configuration.idPrefix.isBlank() ||
                configuration.namePrefix.isBlank() || configuration.addButtonLabel.isBlank() ||
                configuration.unit.id.isBlank() || configuration.unit.symbol.isBlank() ||
                configuration.unit.dimensions.keys.any(String::isBlank)
            ) {
                return "The custom expense configuration is invalid."
            }
            if (configuration.minimum != null && configuration.maximum != null &&
                configuration.minimum > configuration.maximum
            ) {
                return "The custom expense range is invalid."
            }
        }
        mission.inputs.forEach { input ->
            if (input.groupId != null && input.groupId !in groupIds) {
                return "Input '${input.id}' refers to an unknown group."
            }
            if (input.minimum != null && input.maximum != null && input.minimum > input.maximum) {
                return "Input '${input.id}' has an invalid minimum and maximum."
            }
            if (input.unit.id.isBlank() || input.unit.symbol.isBlank() ||
                input.unit.dimensions.keys.any(String::isBlank)
            ) {
                return "Input '${input.id}' needs a valid unit."
            }
        }

        val availableUnits = mission.inputs.associate { it.id to it.unit }.toMutableMap()
        val resultIds = mutableSetOf<String>()
        mission.calculation.steps.forEach { step ->
            if (step.resultId.isBlank() || step.resultId in inputIds || !resultIds.add(step.resultId)) {
                return "Calculation result ids must be non-empty and unique."
            }
            if (step.inputGroupId != null && step.inputGroupId !in groupIds) {
                return "Step '${step.resultId}' refers to an unknown input group."
            }
            val operandIds = stepOperandIds(mission, step)
            if (operandIds.distinct().size != operandIds.size) {
                return "Step '${step.resultId}' contains a duplicate input."
            }
            val requiredOperandCount = if (step.operation == CalculatorOperation.ADD) 2..Int.MAX_VALUE else 2..2
            if (operandIds.size !in requiredOperandCount) {
                return "Step '${step.resultId}' has an invalid number of values."
            }
            val operandUnits = operandIds.map { id ->
                availableUnits[id]
                    ?: return "Step '${step.resultId}' refers to an unknown or future value."
            }
            val firstUnit = operandUnits.first()
            val firstDimensions = firstUnit.normalizedDimensions()
            val expectedDimensions = when (step.operation) {
                CalculatorOperation.ADD, CalculatorOperation.SUBTRACT -> {
                    if (operandUnits.any {
                            it.id != firstUnit.id || it.normalizedDimensions() != firstDimensions
                        }
                    ) {
                        return "Step '${step.resultId}' combines incompatible units."
                    }
                    firstDimensions
                }
                CalculatorOperation.MULTIPLY -> combineDimensions(
                    firstDimensions,
                    operandUnits[1].normalizedDimensions(),
                    1
                )
                CalculatorOperation.DIVIDE -> combineDimensions(
                    firstDimensions,
                    operandUnits[1].normalizedDimensions(),
                    -1
                )
            }
            val resultUnitIsCompatible = when (step.operation) {
                CalculatorOperation.ADD, CalculatorOperation.SUBTRACT ->
                    step.resultUnit.id == firstUnit.id && step.resultUnit.symbol == firstUnit.symbol
                CalculatorOperation.MULTIPLY, CalculatorOperation.DIVIDE -> true
            }
            if (step.resultUnit.id.isBlank() || step.resultUnit.symbol.isBlank() ||
                step.resultUnit.dimensions.keys.any(String::isBlank) ||
                !resultUnitIsCompatible || step.resultUnit.normalizedDimensions() != expectedDimensions
            ) {
                return "Step '${step.resultId}' has an incompatible result unit."
            }
            availableUnits[step.resultId] = step.resultUnit
        }

        val configuredResults = listOf(mission.calculation.primaryResult) + mission.calculation.secondaryResults
        val configuredResultIds = configuredResults.map { it.id }
        if (configuredResults.any { it.id.isBlank() || it.label.isBlank() } ||
            configuredResultIds.distinct().size != configuredResultIds.size
        ) {
            return "Displayed result ids and labels must be non-empty and unique."
        }
        if (configuredResultIds.any { it !in resultIds }) {
            return "Every displayed result must refer to a calculation step."
        }
        mission.calculation.breakdown?.let { breakdown ->
            if (breakdown.title.isBlank() ||
                (breakdown.segmentInputIds.isEmpty() && breakdown.segmentInputGroupId == null) ||
                breakdown.segmentInputIds.any { it !in inputIds } ||
                breakdown.segmentInputIds.distinct().size != breakdown.segmentInputIds.size ||
                (breakdown.segmentInputGroupId != null && breakdown.segmentInputGroupId !in groupIds)
            ) {
                return "The result breakdown refers to invalid inputs."
            }
            val segmentIds = breakdown.segmentInputIds + mission.inputs
                .filter { it.groupId == breakdown.segmentInputGroupId }
                .map(CalculatorInputDefinition::id)
            if (segmentIds.isEmpty()) return "The result breakdown has no inputs."
            val segmentUnits = segmentIds.map { id ->
                mission.inputs.first { it.id == id }.unit
            }
            if (segmentUnits.any {
                    it.id != segmentUnits.first().id ||
                        it.normalizedDimensions() != segmentUnits.first().normalizedDimensions()
                }
            ) {
                return "The result breakdown combines incompatible units."
            }
        }
        mission.calculation.budgetBar?.let { budgetBar ->
            val availableUnit = availableUnits[budgetBar.availableValueId]
                ?: return "The budget bar refers to an unknown available amount."
            val expensesUnit = availableUnits[budgetBar.expensesValueId]
                ?: return "The budget bar refers to an unknown expense amount."
            val remainingUnit = availableUnits[budgetBar.remainingValueId]
                ?: return "The budget bar refers to an unknown remaining amount."
            val units = listOf(availableUnit, expensesUnit, remainingUnit)
            if (budgetBar.title.isBlank() || budgetBar.expensesLabel.isBlank() ||
                budgetBar.remainingLabel.isBlank() || units.any {
                    it.id != availableUnit.id ||
                        it.normalizedDimensions() != availableUnit.normalizedDimensions()
                }
            ) {
                return "The budget bar combines incompatible values."
            }
        }
        return null
    }

    private fun stepOperandIds(
        mission: CalculatorMissionDefinition,
        step: CalculatorStep
    ): List<String> {
        val operandIds = mutableListOf<String>()
        step.leftValueId?.let(operandIds::add)
        step.rightValueId?.let(operandIds::add)
        step.inputGroupId?.let { groupId ->
            mission.inputs.filter { it.groupId == groupId }.forEach { operandIds += it.id }
        }
        return operandIds
    }

    private fun CalculatorUnit.normalizedDimensions(): Map<String, Int> =
        dimensions.filterValues { it != 0 }

    private fun combineDimensions(
        left: Map<String, Int>,
        right: Map<String, Int>,
        rightSign: Int
    ): Map<String, Int> = (left.keys + right.keys).associateWith { key ->
        (left[key] ?: 0) + (right[key] ?: 0) * rightSign
    }.filterValues { it != 0 }

    private fun CalculatorInterpretationRule.matches(value: BigDecimal): Boolean {
        val comparison = value.compareTo(threshold)
        return when (this.comparison) {
            CalculatorComparison.LESS_THAN -> comparison < 0
            CalculatorComparison.LESS_THAN_OR_EQUAL -> comparison <= 0
            CalculatorComparison.EQUAL -> comparison == 0
            CalculatorComparison.GREATER_THAN_OR_EQUAL -> comparison >= 0
            CalculatorComparison.GREATER_THAN -> comparison > 0
        }
    }
}
