package com.molokosoft.decisionengine.premiumfeatures.roadmaptosuccess.calculator

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.molokosoft.decisionengine.commonuielements.buttons.ActionButtonWithSecondaryText
import com.molokosoft.decisionengine.premiumfeatures.roadmaptosuccess.calculator.model.CalculatorCalculationEngine
import com.molokosoft.decisionengine.premiumfeatures.roadmaptosuccess.calculator.model.CalculatorCustomExpense
import com.molokosoft.decisionengine.premiumfeatures.roadmaptosuccess.calculator.model.CalculatorCustomExpenseConfiguration
import com.molokosoft.decisionengine.premiumfeatures.roadmaptosuccess.calculator.model.CalculatorEvaluation
import com.molokosoft.decisionengine.premiumfeatures.roadmaptosuccess.calculator.model.CalculatorInputDefinition
import com.molokosoft.decisionengine.premiumfeatures.roadmaptosuccess.calculator.model.CalculatorInputGroup
import com.molokosoft.decisionengine.premiumfeatures.roadmaptosuccess.calculator.model.CalculatorInputType
import com.molokosoft.decisionengine.premiumfeatures.roadmaptosuccess.calculator.model.CalculatorMissionDefinition
import com.molokosoft.decisionengine.premiumfeatures.roadmaptosuccess.calculator.model.CalculatorMissionUiState
import com.molokosoft.decisionengine.premiumfeatures.roadmaptosuccess.calculator.model.CalculatorResultTone
import com.molokosoft.decisionengine.premiumfeatures.roadmaptosuccess.calculator.model.CalculatorValue
import com.molokosoft.decisionengine.premiumfeatures.roadmaptosuccess.calculator.viewmodel.CalculatorMissionViewModel
import com.molokosoft.decisionengine.premiumfeatures.roadmaptosuccess.common.MissionSuccessScreen
import com.molokosoft.decisionengine.premiumfeatures.roadmaptosuccess.common.MissionWhyItMattersCard
import com.molokosoft.decisionengine.premiumfeatures.roadmaptosuccess.common.RoadmapMissionHeader
import com.molokosoft.decisionengine.theme.DecisionBlue
import com.molokosoft.decisionengine.theme.DecisionBlueLight
import com.molokosoft.decisionengine.theme.DecisionBlueMedium
import com.molokosoft.decisionengine.theme.DecisionBlueMediumLight
import com.molokosoft.decisionengine.theme.DecisionGreen
import com.molokosoft.decisionengine.theme.LocalAppTypography
import com.molokosoft.decisionengine.theme.Orange
import java.math.BigDecimal
import java.math.MathContext
import java.util.Locale

@Composable
fun CalculatorMissionRoute(
    mission: CalculatorMissionDefinition,
    modifier: Modifier = Modifier,
    onContinueAfterCompletion: () -> Unit = {},
    missionViewModel: CalculatorMissionViewModel = viewModel()
) {
    val viewModelState = missionViewModel.uiState.collectAsStateWithLifecycle().value
    var showSuccess by rememberSaveable(mission.id) { mutableStateOf(false) }

    LaunchedEffect(mission) {
        missionViewModel.bindMission(mission)
    }

    if (showSuccess) {
        MissionSuccessScreen(
            title = "Mission ${mission.missionNumber} complete!",
            text = "Your calculation is saved. You can return to this mission to update your values.",
            onContinue = {
                showSuccess = false
                onContinueAfterCompletion()
            },
            modifier = modifier
        )
        return
    }

    val state = if (viewModelState.missionId == mission.id) {
        viewModelState
    } else {
        CalculatorMissionUiState()
    }

    CalculatorMissionScreen(
        mission = mission,
        state = state,
        onInputChanged = missionViewModel::updateInput,
        onAddCustomExpense = missionViewModel::addCustomExpense,
        onCustomExpenseNameChanged = missionViewModel::updateCustomExpenseName,
        onCustomExpenseAmountChanged = missionViewModel::updateCustomExpenseAmount,
        onRemoveCustomExpense = missionViewModel::removeCustomExpense,
        onSaveCalculation = {
            if (missionViewModel.saveCalculation()) {
                showSuccess = true
            }
        },
        modifier = modifier
    )
}

@Composable
fun CalculatorMissionScreen(
    mission: CalculatorMissionDefinition,
    state: CalculatorMissionUiState,
    onInputChanged: (inputId: String, value: String) -> Unit,
    onAddCustomExpense: () -> Unit = {},
    onCustomExpenseNameChanged: (expenseId: String, name: String) -> Unit = { _, _ -> },
    onCustomExpenseAmountChanged: (expenseId: String, amount: String) -> Unit = { _, _ -> },
    onRemoveCustomExpense: (expenseId: String) -> Unit = {},
    onSaveCalculation: () -> Unit,
    modifier: Modifier = Modifier
) {
    val typography = LocalAppTypography.current
    val focusManager = LocalFocusManager.current
    val ungroupedInputs = mission.inputs.filter { it.groupId == null }
    val renderedInputs = mission.inputGroups.flatMap { group ->
        mission.inputs.filter { it.groupId == group.id }.map(CalculatorInputDefinition::id) +
            state.customExpenses.filter { mission.customExpenseConfiguration?.groupId == group.id }
                .map(CalculatorCustomExpense::id)
    } + ungroupedInputs.map(CalculatorInputDefinition::id)
    val lastInputId = renderedInputs.lastOrNull().orEmpty()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        RoadmapMissionHeader(
            missionNumber = mission.missionNumber,
            title = mission.title,
            description = mission.description,
            iconResource = mission.iconResource
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = mission.calculatorExplanation,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(DecisionBlueLight)
                .padding(16.dp),
            textAlign = TextAlign.Center,
            fontSize = typography.bodyLarge.fontSize,
            color = Color.Black
        )

        Spacer(modifier = Modifier.height(12.dp))

        MissionWhyItMattersCard(
            missionId = mission.id,
            explanation = mission.whyItMatters
        )

        Spacer(modifier = Modifier.height(18.dp))

        mission.inputGroups.forEach { group ->
            val groupInputs = mission.inputs.filter { it.groupId == group.id }
            val customExpenses = state.customExpenses.filter {
                mission.customExpenseConfiguration?.groupId == group.id
            }
            if (groupInputs.isNotEmpty() || customExpenses.isNotEmpty() ||
                mission.customExpenseConfiguration?.groupId == group.id
            ) {
                CalculatorInputGroupCard(
                    group = group,
                    inputs = groupInputs,
                    state = state,
                    onInputChanged = onInputChanged,
                    customExpenses = customExpenses,
                    customExpenseConfiguration = mission.customExpenseConfiguration,
                    onAddCustomExpense = onAddCustomExpense,
                    onCustomExpenseNameChanged = onCustomExpenseNameChanged,
                    onCustomExpenseAmountChanged = onCustomExpenseAmountChanged,
                    onRemoveCustomExpense = onRemoveCustomExpense,
                    lastInputId = lastInputId,
                    onNext = { focusManager.moveFocus(FocusDirection.Down) },
                    onDone = { focusManager.clearFocus() }
                )
                Spacer(modifier = Modifier.height(12.dp))
            }
        }

        if (ungroupedInputs.isNotEmpty()) {
            CalculatorInputGroupCard(
                group = CalculatorInputGroup(id = "other", title = "Other inputs"),
                inputs = ungroupedInputs,
                state = state,
                onInputChanged = onInputChanged,
                customExpenses = emptyList(),
                customExpenseConfiguration = null,
                onAddCustomExpense = onAddCustomExpense,
                onCustomExpenseNameChanged = onCustomExpenseNameChanged,
                onCustomExpenseAmountChanged = onCustomExpenseAmountChanged,
                onRemoveCustomExpense = onRemoveCustomExpense,
                lastInputId = lastInputId,
                onNext = { focusManager.moveFocus(FocusDirection.Down) },
                onDone = { focusManager.clearFocus() }
            )
            Spacer(modifier = Modifier.height(12.dp))
        }

        CalculatorResultCard(
            mission = mission,
            evaluation = state.evaluation,
            customExpenses = state.customExpenses
        )

        mission.sampleDataDisclaimer?.let { disclaimer ->
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = disclaimer,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFFF4F6F8))
                    .padding(12.dp),
                textAlign = TextAlign.Center,
                fontSize = typography.bodySmall.fontSize,
                color = Color.DarkGray
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        ActionButtonWithSecondaryText(
            actionText = "Save Calculation",
            onAction = onSaveCalculation,
            actionEnabled = state.evaluation is CalculatorEvaluation.Ready,
            secondaryText = if (state.isSaved) {
                "Saved for this mission. You can return and edit these values."
            } else {
                ""
            },
            onSecondaryAction = null,
            secondaryTextSpacing = if (state.isSaved) 8.dp else 0.dp,
            secondaryTextDecoration = null
        )

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun CalculatorInputGroupCard(
    group: CalculatorInputGroup,
    inputs: List<CalculatorInputDefinition>,
    state: CalculatorMissionUiState,
    onInputChanged: (inputId: String, value: String) -> Unit,
    customExpenses: List<CalculatorCustomExpense>,
    customExpenseConfiguration: CalculatorCustomExpenseConfiguration?,
    onAddCustomExpense: () -> Unit,
    onCustomExpenseNameChanged: (expenseId: String, name: String) -> Unit,
    onCustomExpenseAmountChanged: (expenseId: String, amount: String) -> Unit,
    onRemoveCustomExpense: (expenseId: String) -> Unit,
    lastInputId: String,
    onNext: () -> Unit,
    onDone: () -> Unit
) {
    val typography = LocalAppTypography.current
    val shape = RoundedCornerShape(18.dp)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Color.White, shape)
            .border(1.dp, DecisionBlue.copy(alpha = 0.35f), shape)
            .padding(14.dp)
    ) {
        Text(
            text = group.title,
            fontSize = typography.titleSmall.fontSize,
            fontWeight = FontWeight.SemiBold,
            color = DecisionBlue
        )
        group.description?.let {
            Text(
                text = it,
                modifier = Modifier.padding(top = 2.dp, bottom = 8.dp),
                fontSize = typography.bodySmall.fontSize,
                color = Color.DarkGray
            )
        }
        inputs.forEachIndexed { index, input ->
            CalculatorNumericInput(
                input = input,
                value = state.inputValues[input.id].orEmpty(),
                error = (state.evaluation as? CalculatorEvaluation.InvalidInput)
                    ?.takeIf { it.inputId == input.id }?.message,
                onValueChanged = { onInputChanged(input.id, it) },
                onNext = onNext,
                onDone = onDone,
                imeAction = if (input.id == lastInputId) ImeAction.Done else ImeAction.Next
            )
            if (index < inputs.lastIndex) Spacer(modifier = Modifier.height(10.dp))
        }

        customExpenseConfiguration?.takeIf { it.groupId == group.id }?.let { configuration ->
            customExpenses.forEach { expense ->
                Spacer(modifier = Modifier.height(10.dp))
                CalculatorCustomExpenseRow(
                    expense = expense,
                    configuration = configuration,
                    error = (state.evaluation as? CalculatorEvaluation.InvalidInput)
                        ?.takeIf { it.inputId == expense.id }?.message,
                    onNameChanged = { onCustomExpenseNameChanged(expense.id, it) },
                    onAmountChanged = { onCustomExpenseAmountChanged(expense.id, it) },
                    onRemove = { onRemoveCustomExpense(expense.id) },
                    onNext = onNext,
                    onDone = onDone,
                    imeAction = if (expense.id == lastInputId) ImeAction.Done else ImeAction.Next
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            TextButton(
                onClick = onAddCustomExpense,
                enabled = customExpenses.size < 100
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Text(
                    text = configuration.addButtonLabel,
                    modifier = Modifier.padding(start = 4.dp)
                )
            }
        }
    }
}

@Composable
private fun CalculatorCustomExpenseRow(
    expense: CalculatorCustomExpense,
    configuration: CalculatorCustomExpenseConfiguration,
    error: String?,
    onNameChanged: (String) -> Unit,
    onAmountChanged: (String) -> Unit,
    onRemove: () -> Unit,
    onNext: () -> Unit,
    onDone: () -> Unit,
    imeAction: ImeAction
) {
    val shape = RoundedCornerShape(14.dp)
    val input = CalculatorInputDefinition(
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

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(DecisionBlueLight.copy(alpha = 0.65f), shape)
            .border(1.dp, DecisionBlue.copy(alpha = 0.2f), shape)
            .padding(10.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = expense.name,
                onValueChange = { onNameChanged(it) },
                modifier = Modifier.weight(1f),
                label = { Text("Expense name") },
                placeholder = { Text(configuration.namePlaceholder) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Text,
                    imeAction = ImeAction.Next
                ),
                keyboardActions = KeyboardActions(onNext = { onNext() }),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    focusedBorderColor = DecisionBlue,
                    unfocusedBorderColor = DecisionBlueMediumLight,
                    cursorColor = Color.Black,
                    focusedTextColor = Color.Black,
                    unfocusedTextColor = Color.Black,
                    focusedLabelColor = DecisionBlue,
                    unfocusedLabelColor = Color.DarkGray
                ),
                shape = RoundedCornerShape(12.dp)
            )
            IconButton(onClick = onRemove) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Remove ${expense.name.ifBlank { "expense" }}",
                    tint = DecisionBlue
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        CalculatorNumericInput(
            input = input,
            value = expense.amount,
            error = error,
            onValueChanged = onAmountChanged,
            onNext = onNext,
            onDone = onDone,
            imeAction = imeAction
        )
    }
}

@Composable
private fun CalculatorNumericInput(
    input: CalculatorInputDefinition,
    value: String,
    error: String?,
    onValueChanged: (String) -> Unit,
    onNext: () -> Unit,
    onDone: () -> Unit,
    imeAction: ImeAction
) {
    val typography = LocalAppTypography.current
    val locale = Locale.getDefault()

    OutlinedTextField(
        value = value,
        onValueChange = { onValueChanged(it.take(40)) },
        modifier = Modifier.fillMaxWidth(),
        label = { Text(input.label) },
        placeholder = { input.placeholder?.let { Text(it) } },
        trailingIcon = { Text(input.unit.symbol, color = DecisionBlue) },
        supportingText = {
            Column {
                Text(if (input.required) "Required" else "Optional")
                input.description?.let { Text(it) }
                if (input.minimum != null || input.maximum != null) {
                    val range = when {
                        input.minimum != null && input.maximum != null ->
                            "Range: ${CalculatorCalculationEngine.formatAmount(input.minimum, locale)}–${CalculatorCalculationEngine.formatAmount(input.maximum, locale)} ${input.unit.symbol}"
                        input.minimum != null ->
                            "Minimum: ${CalculatorCalculationEngine.formatAmount(input.minimum, locale)} ${input.unit.symbol}"
                        else ->
                            "Maximum: ${CalculatorCalculationEngine.formatAmount(input.maximum!!, locale)} ${input.unit.symbol}"
                    }
                    Text(range)
                }
                if (error != null) Text(error, color = Color(0xFFB3261E))
            }
        },
        isError = error != null,
        singleLine = true,
        keyboardOptions = KeyboardOptions(
            keyboardType = if (input.inputType == CalculatorInputType.INTEGER) {
                KeyboardType.Number
            } else {
                KeyboardType.Decimal
            },
            imeAction = imeAction
        ),
        keyboardActions = KeyboardActions(
            onNext = { onNext() },
            onDone = { onDone() }
        ),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = DecisionBlueLight,
            unfocusedContainerColor = DecisionBlueLight,
            focusedBorderColor = DecisionBlue,
            unfocusedBorderColor = DecisionBlueMediumLight,
            cursorColor = Color.Black,
            focusedTextColor = Color.Black,
            unfocusedTextColor = Color.Black,
            focusedLabelColor = DecisionBlue,
            unfocusedLabelColor = Color.DarkGray
        ),
        shape = RoundedCornerShape(12.dp)
    )
}

@Composable
private fun CalculatorResultCard(
    mission: CalculatorMissionDefinition,
    evaluation: CalculatorEvaluation,
    customExpenses: List<CalculatorCustomExpense>
) {
    val typography = LocalAppTypography.current
    val locale = Locale.getDefault()
    val shape = RoundedCornerShape(20.dp)
    val allInputs = mission.inputs + customExpenses.mapNotNull { expense ->
        mission.customExpenseConfiguration?.let { expense.toInputDefinition(it) }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(DecisionBlueLight, shape)
            .border(1.dp, DecisionBlue.copy(alpha = 0.3f), shape)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Your live result",
            fontSize = typography.titleMedium.fontSize,
            fontWeight = FontWeight.SemiBold,
            color = DecisionBlue
        )

        Spacer(modifier = Modifier.height(8.dp))

        when (evaluation) {
            CalculatorEvaluation.NotCalculated -> ResultMessage("Enter your values to calculate a result.")
            is CalculatorEvaluation.MissingInputs -> {
                val labels = evaluation.inputIds.mapNotNull { id -> allInputs.firstOrNull { it.id == id }?.label }
                ResultMessage(
                    if (labels.isEmpty()) "Enter the values used in this calculation to see the result."
                    else "Add a value for ${labels.joinToString()} to see the result."
                )
            }
            is CalculatorEvaluation.InvalidInput -> ResultMessage("Check the highlighted value to update the result.")
            is CalculatorEvaluation.DivisionByZero -> ResultMessage("A calculation step divides by zero. Change the inputs to continue.")
            is CalculatorEvaluation.InvalidConfiguration -> ResultMessage(
                "This calculator's setup is invalid: ${evaluation.message}"
            )
            is CalculatorEvaluation.Ready -> {
                val primaryValue = evaluation.values[evaluation.primaryResult.id]
                if (primaryValue == null) {
                    ResultMessage("The primary result is unavailable.")
                } else {
                    Text(
                        text = evaluation.primaryResult.label,
                        fontSize = typography.bodyLarge.fontSize,
                        color = Color.Black
                    )
                    Text(
                        text = "${CalculatorCalculationEngine.formatAmount(primaryValue.amount, locale)} ${primaryValue.unit.symbol}",
                        modifier = Modifier.padding(vertical = 2.dp),
                        fontSize = 34.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Black
                    )

                    val toneColor = when (evaluation.interpretation.tone) {
                        CalculatorResultTone.NEUTRAL -> DecisionBlueLight
                        CalculatorResultTone.POSITIVE -> DecisionGreen.copy(alpha = 0.38f)
                        CalculatorResultTone.WARNING -> Orange.copy(alpha = 0.22f)
                    }
                    Text(
                        text = evaluation.interpretation.message,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(toneColor)
                            .padding(12.dp),
                        textAlign = TextAlign.Center,
                        fontSize = typography.bodyLarge.fontSize,
                        color = Color.Black
                    )

                    evaluation.secondaryResults
                        .filter { it.id != mission.calculation.budgetBar?.expensesValueId }
                        .forEach { result ->
                        val value = evaluation.values[result.id]
                        if (value != null) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(result.label, color = Color.Black, fontSize = typography.bodyLarge.fontSize)
                                Text(
                                    "${CalculatorCalculationEngine.formatAmount(value.amount, locale)} ${value.unit.symbol}",
                                    color = Color.Black,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = typography.bodyLarge.fontSize
                                )
                            }
                        }
                    }

                    mission.calculation.breakdown?.let { breakdown ->
                        val segmentIds = breakdown.segmentInputIds + allInputs
                            .filter { it.groupId == breakdown.segmentInputGroupId }
                            .map(CalculatorInputDefinition::id)
                        val segments = segmentIds.distinct().mapNotNull { id ->
                            val input = allInputs.firstOrNull { it.id == id }
                            val value = evaluation.values[id]
                            if (input == null || value == null) null else input to value
                        }
                        val canShowBreakdown = segments.isNotEmpty() && segments.all { it.second.amount >= BigDecimal.ZERO } &&
                            segments.sumOf { it.second.amount } > BigDecimal.ZERO
                        if (canShowBreakdown) {
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = breakdown.title,
                                modifier = Modifier.fillMaxWidth(),
                                fontWeight = FontWeight.SemiBold,
                                fontSize = typography.titleSmall.fontSize,
                                color = Color.Black
                            )
                            ExpenseBreakdown(segments = segments)
                        }
                    }

                    mission.calculation.budgetBar?.let { budgetBar ->
                        val available = evaluation.values[budgetBar.availableValueId]
                        val expenses = evaluation.values[budgetBar.expensesValueId]
                        val remaining = evaluation.values[budgetBar.remainingValueId]
                        if (available != null && expenses != null && remaining != null) {
                            Spacer(modifier = Modifier.height(18.dp))
                            MonthlyBudgetBar(
                                title = budgetBar.title,
                                expensesLabel = budgetBar.expensesLabel,
                                expenses = expenses,
                                remainingLabel = budgetBar.remainingLabel,
                                remaining = remaining,
                                available = available,
                                locale = locale
                            )
                        }
                    }
                }
            }
        }

        Text(
            text = "Calculated locally. No AI request is sent.",
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp),
            textAlign = TextAlign.Center,
            fontSize = typography.bodySmall.fontSize,
            color = Color.DarkGray
        )
    }
}

@Composable
private fun MonthlyBudgetBar(
    title: String,
    expensesLabel: String,
    expenses: CalculatorValue,
    remainingLabel: String,
    remaining: CalculatorValue,
    available: CalculatorValue,
    locale: Locale
) {
    val typography = LocalAppTypography.current
    val expensesAmount = expenses.amount.max(BigDecimal.ZERO)
    val availableAmount = available.amount.max(BigDecimal.ZERO)
    val remainingAmount = remaining.amount.max(BigDecimal.ZERO)
    val scaleBase = if (expensesAmount > availableAmount) expensesAmount else availableAmount
    val scale = if (scaleBase > BigDecimal.ZERO) scaleBase else BigDecimal.ONE
    val expensesWeight = expensesAmount.divide(scale, MathContext.DECIMAL64).toFloat().coerceIn(0f, 1f)
    val remainingWeight = remainingAmount.divide(scale, MathContext.DECIMAL64).toFloat().coerceIn(0f, 1f)
    val overBudget = expenses.amount > available.amount
    val expensesColor = if (overBudget) Color(0xFFE49893) else DecisionBlueMedium
    val remainingColor = if (overBudget) Color(0xFFEBD18F) else Color(0xFFA8D5A2)

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = title,
            modifier = Modifier.fillMaxWidth(),
            fontSize = typography.titleSmall.fontSize,
            fontWeight = FontWeight.SemiBold,
            color = Color.Black
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp)
                .height(20.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Color.White)
        ) {
            if (expensesWeight > 0f) {
                Box(
                    modifier = Modifier
                        .weight(expensesWeight)
                        .fillMaxSize()
                        .background(expensesColor)
                )
            }
            if (remainingWeight > 0f) {
                Box(
                    modifier = Modifier
                        .weight(remainingWeight)
                        .fillMaxSize()
                        .background(remainingColor)
                )
            }
        }

        BudgetLegendRow(
            label = expensesLabel,
            value = expenses.amount,
            unit = expenses.unit.symbol,
            color = expensesColor,
            locale = locale
        )
        BudgetLegendRow(
            label = remainingLabel,
            value = remaining.amount,
            unit = remaining.unit.symbol,
            color = remainingColor,
            locale = locale
        )
    }
}

@Composable
private fun BudgetLegendRow(
    label: String,
    value: BigDecimal,
    unit: String,
    color: Color,
    locale: Locale
) {
    val typography = LocalAppTypography.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(color)
            )
            Text(
                text = label,
                modifier = Modifier.padding(start = 8.dp),
                fontSize = typography.bodySmall.fontSize,
                color = Color.Black
            )
        }
        Text(
            text = "${CalculatorCalculationEngine.formatAmount(value, locale)} $unit",
            fontSize = typography.bodySmall.fontSize,
            fontWeight = FontWeight.SemiBold,
            color = Color.Black
        )
    }
}

private fun CalculatorCustomExpense.toInputDefinition(
    configuration: CalculatorCustomExpenseConfiguration
) = CalculatorInputDefinition(
    id = id,
    label = name.ifBlank { configuration.namePrefix },
    unit = configuration.unit,
    required = configuration.required,
    placeholder = configuration.amountPlaceholder,
    minimum = configuration.minimum,
    maximum = configuration.maximum,
    inputType = configuration.inputType,
    groupId = configuration.groupId
)

@Composable
private fun ResultMessage(message: String) {
    val typography = LocalAppTypography.current
    Text(
        text = message,
        modifier = Modifier.padding(vertical = 8.dp),
        textAlign = TextAlign.Center,
        fontSize = typography.bodyLarge.fontSize,
        color = Color.Black
    )
}

@Composable
private fun ExpenseBreakdown(
    segments: List<Pair<CalculatorInputDefinition, CalculatorValue>>
) {
    val typography = LocalAppTypography.current
    val colors = listOf(DecisionBlue, DecisionBlueMedium, DecisionBlueMediumLight)
    val visibleSegments = segments.filter { it.second.amount > BigDecimal.ZERO }
    val total = visibleSegments.sumOf { it.second.amount }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp)
            .height(18.dp)
            .clip(RoundedCornerShape(9.dp))
    ) {
        visibleSegments.forEachIndexed { index, segment ->
            val weight = segment.second.amount.divide(total, MathContext.DECIMAL64).toFloat()
            Box(
                modifier = Modifier
                    .weight(weight)
                    .fillMaxSize()
                    .background(colors[index % colors.size])
            )
        }
    }

    segments.forEachIndexed { index, (input, value) ->
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(colors[index % colors.size])
                )
                Text(
                    text = input.label,
                    modifier = Modifier.padding(start = 8.dp),
                    fontSize = typography.bodySmall.fontSize,
                    color = Color.Black
                )
            }
            Text(
                text = "${CalculatorCalculationEngine.formatAmount(value.amount)} ${value.unit.symbol}",
                fontSize = typography.bodySmall.fontSize,
                color = Color.Black
            )
        }
    }
}
