package com.molokosoft.decisionengine.premiumfeatures.roadmaptosuccess.calculator.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import com.molokosoft.decisionengine.premiumfeatures.roadmaptosuccess.calculator.model.CalculatorCalculationEngine
import com.molokosoft.decisionengine.premiumfeatures.roadmaptosuccess.calculator.model.CalculatorCustomExpense
import com.molokosoft.decisionengine.premiumfeatures.roadmaptosuccess.calculator.model.CalculatorEvaluation
import com.molokosoft.decisionengine.premiumfeatures.roadmaptosuccess.calculator.model.CalculatorMissionDefinition
import com.molokosoft.decisionengine.premiumfeatures.roadmaptosuccess.calculator.model.CalculatorMissionUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class CalculatorMissionViewModel(
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {
    private val _uiState = MutableStateFlow(CalculatorMissionUiState())
    val uiState = _uiState.asStateFlow()

    private var activeMission: CalculatorMissionDefinition? = null

    fun bindMission(mission: CalculatorMissionDefinition) {
        if (activeMission == mission && _uiState.value.missionId == mission.id) return

        activeMission = mission
        val prefix = missionPrefix(mission.id)
        val hasSavedCalculation = savedStateHandle.get<Boolean>("$prefix.hasSaved") == true
        val hasDraftValues = mission.inputs.any { input ->
            savedStateHandle.contains("$prefix.draft.${input.id}")
        } || savedStateHandle.contains("$prefix.draft.custom.count")
        val savedValues = readInputValues(mission, prefix, "saved")
        val draftValues = readInputValues(mission, prefix, "draft")
        val savedExpenses = readCustomExpenses(prefix, "saved")
        val draftExpenses = readCustomExpenses(prefix, "draft")

        val inputValues = mission.inputs.associate { input ->
            input.id to when {
                hasDraftValues && draftValues.containsKey(input.id) -> draftValues.getValue(input.id)
                hasSavedCalculation && savedValues.containsKey(input.id) -> savedValues.getValue(input.id)
                input.initialValue != null -> CalculatorCalculationEngine.formatInputInitial(input.initialValue)
                else -> ""
            }
        }
        val customExpenses = when {
            hasDraftValues -> draftExpenses
            hasSavedCalculation -> savedExpenses
            else -> emptyList()
        }
        val evaluation = CalculatorCalculationEngine.calculate(mission, inputValues, customExpenses)
        _uiState.value = CalculatorMissionUiState(
            missionId = mission.id,
            inputValues = inputValues,
            customExpenses = customExpenses,
            evaluation = evaluation,
            isSaved = hasSavedCalculation && inputValues == savedValues && customExpenses == savedExpenses
        )
        persistEntries(mission, inputValues, customExpenses, "draft")
    }

    fun updateInput(inputId: String, value: String) {
        val mission = activeMission ?: return
        if (mission.inputs.none { it.id == inputId }) return
        updateState(mission, inputValues = _uiState.value.inputValues + (inputId to value))
    }

    fun addCustomExpense() {
        val mission = activeMission ?: return
        val configuration = mission.customExpenseConfiguration ?: return
        if (_uiState.value.customExpenses.size >= MAX_CUSTOM_EXPENSES) return
        val prefix = missionPrefix(mission.id)
        val nextNumber = (savedStateHandle.get<Int>("$prefix.nextExpenseNumber") ?: 1).coerceAtLeast(1)
        savedStateHandle["$prefix.nextExpenseNumber"] = nextNumber + 1

        val expense = CalculatorCustomExpense(
            id = "${configuration.idPrefix}_$nextNumber",
            name = "${configuration.namePrefix} $nextNumber",
            amount = ""
        )
        updateState(mission, customExpenses = _uiState.value.customExpenses + expense)
    }

    fun updateCustomExpenseName(expenseId: String, name: String) {
        val mission = activeMission ?: return
        updateState(
            mission,
            customExpenses = _uiState.value.customExpenses.map { expense ->
                if (expense.id == expenseId) expense.copy(name = name.take(60)) else expense
            }
        )
    }

    fun updateCustomExpenseAmount(expenseId: String, amount: String) {
        val mission = activeMission ?: return
        updateState(
            mission,
            customExpenses = _uiState.value.customExpenses.map { expense ->
                if (expense.id == expenseId) expense.copy(amount = amount.take(40)) else expense
            }
        )
    }

    fun removeCustomExpense(expenseId: String) {
        val mission = activeMission ?: return
        updateState(
            mission,
            customExpenses = _uiState.value.customExpenses.filterNot { it.id == expenseId }
        )
    }

    fun saveCalculation(): Boolean {
        val mission = activeMission ?: return false
        val currentState = _uiState.value
        if (currentState.evaluation !is CalculatorEvaluation.Ready) return false

        persistEntries(mission, currentState.inputValues, currentState.customExpenses, "saved")
        persistEntries(mission, currentState.inputValues, currentState.customExpenses, "draft")
        savedStateHandle["${missionPrefix(mission.id)}.hasSaved"] = true
        _uiState.value = currentState.copy(isSaved = true)
        return true
    }

    private fun updateState(
        mission: CalculatorMissionDefinition,
        inputValues: Map<String, String> = _uiState.value.inputValues,
        customExpenses: List<CalculatorCustomExpense> = _uiState.value.customExpenses
    ) {
        val prefix = missionPrefix(mission.id)
        val hasSavedCalculation = savedStateHandle.get<Boolean>("$prefix.hasSaved") == true
        val savedValues = readInputValues(mission, prefix, "saved")
        val savedExpenses = readCustomExpenses(prefix, "saved")
        _uiState.value = _uiState.value.copy(
            inputValues = inputValues,
            customExpenses = customExpenses,
            evaluation = CalculatorCalculationEngine.calculate(mission, inputValues, customExpenses),
            isSaved = hasSavedCalculation && inputValues == savedValues && customExpenses == savedExpenses
        )
        persistEntries(mission, inputValues, customExpenses, "draft")
    }

    private fun readInputValues(
        mission: CalculatorMissionDefinition,
        prefix: String,
        type: String
    ): Map<String, String> = mission.inputs.mapNotNull { input ->
        savedStateHandle.get<String>("$prefix.$type.${input.id}")?.let { input.id to it }
    }.toMap()

    private fun readCustomExpenses(prefix: String, type: String): List<CalculatorCustomExpense> {
        val count = (savedStateHandle.get<Int>("$prefix.$type.custom.count") ?: 0).coerceIn(0, MAX_CUSTOM_EXPENSES)
        return (0 until count).mapNotNull { index ->
            val itemPrefix = "$prefix.$type.custom.$index"
            val id = savedStateHandle.get<String>("$itemPrefix.id") ?: return@mapNotNull null
            CalculatorCustomExpense(
                id = id,
                name = savedStateHandle.get<String>("$itemPrefix.name").orEmpty(),
                amount = savedStateHandle.get<String>("$itemPrefix.amount").orEmpty()
            )
        }
    }

    private fun persistEntries(
        mission: CalculatorMissionDefinition,
        inputValues: Map<String, String>,
        customExpenses: List<CalculatorCustomExpense>,
        type: String
    ) {
        val prefix = missionPrefix(mission.id)
        mission.inputs.forEach { input ->
            savedStateHandle["$prefix.$type.${input.id}"] = inputValues[input.id].orEmpty()
        }
        savedStateHandle["$prefix.$type.custom.count"] = customExpenses.size
        customExpenses.forEachIndexed { index, expense ->
            val itemPrefix = "$prefix.$type.custom.$index"
            savedStateHandle["$itemPrefix.id"] = expense.id
            savedStateHandle["$itemPrefix.name"] = expense.name
            savedStateHandle["$itemPrefix.amount"] = expense.amount
        }
    }

    private fun missionPrefix(missionId: String) = "calculator-mission.$missionId"

    private companion object {
        const val MAX_CUSTOM_EXPENSES = 100
    }
}
