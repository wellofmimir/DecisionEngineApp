package com.molokosoft.decisionengine.premiumfeatures.roadmaptosuccess.calculator.data

import com.molokosoft.decisionengine.R
import com.molokosoft.decisionengine.premiumfeatures.roadmaptosuccess.calculator.model.CalculatorBreakdownDefinition
import com.molokosoft.decisionengine.premiumfeatures.roadmaptosuccess.calculator.model.CalculatorBudgetBarDefinition
import com.molokosoft.decisionengine.premiumfeatures.roadmaptosuccess.calculator.model.CalculatorComparison
import com.molokosoft.decisionengine.premiumfeatures.roadmaptosuccess.calculator.model.CalculatorCustomExpenseConfiguration
import com.molokosoft.decisionengine.premiumfeatures.roadmaptosuccess.calculator.model.CalculatorDefinition
import com.molokosoft.decisionengine.premiumfeatures.roadmaptosuccess.calculator.model.CalculatorInputDefinition
import com.molokosoft.decisionengine.premiumfeatures.roadmaptosuccess.calculator.model.CalculatorInputGroup
import com.molokosoft.decisionengine.premiumfeatures.roadmaptosuccess.calculator.model.CalculatorInputType
import com.molokosoft.decisionengine.premiumfeatures.roadmaptosuccess.calculator.model.CalculatorInterpretationRule
import com.molokosoft.decisionengine.premiumfeatures.roadmaptosuccess.calculator.model.CalculatorMissionDefinition
import com.molokosoft.decisionengine.premiumfeatures.roadmaptosuccess.calculator.model.CalculatorOperation
import com.molokosoft.decisionengine.premiumfeatures.roadmaptosuccess.calculator.model.CalculatorResultDefinition
import com.molokosoft.decisionengine.premiumfeatures.roadmaptosuccess.calculator.model.CalculatorResultTone
import com.molokosoft.decisionengine.premiumfeatures.roadmaptosuccess.calculator.model.CalculatorStep
import com.molokosoft.decisionengine.premiumfeatures.roadmaptosuccess.calculator.model.CalculatorUnit
import java.math.BigDecimal

private val usd = CalculatorUnit(
    id = "usd",
    symbol = "USD",
    dimensions = mapOf("currency:usd" to 1)
)

val financialFoundationCalculatorMission = CalculatorMissionDefinition(
    id = "build_financial_foundation",
    missionNumber = 2,
    title = "Build your financial foundation",
    description = "Make the numbers behind your next step easier to understand.",
    calculatorExplanation = "Enter a monthly budget and your regular expenses to see the amount left over.",
    whyItMatters = "A clear estimate of your monthly buffer can help you compare options and spot a potential shortfall before committing. Adjust the figures to reflect your own situation.",
    iconResource = R.drawable.dollar_foreground,
    inputGroups = listOf(
        CalculatorInputGroup(
            id = "resources",
            title = "Monthly resources",
            description = "The amount available for your monthly plan."
        ),
        CalculatorInputGroup(
            id = "expenses",
            title = "Monthly expenses",
            description = "Enter the expenses you want to include in this estimate."
        )
    ),
    inputs = listOf(
        CalculatorInputDefinition(
            id = "monthly_budget",
            label = "Available monthly budget",
            description = "The total amount available each month.",
            unit = usd,
            initialValue = BigDecimal("1800"),
            minimum = BigDecimal.ZERO,
            inputType = CalculatorInputType.DECIMAL,
            groupId = "resources"
        ),
        CalculatorInputDefinition(
            id = "accommodation",
            label = "Accommodation",
            unit = usd,
            initialValue = BigDecimal("800"),
            minimum = BigDecimal.ZERO,
            inputType = CalculatorInputType.DECIMAL,
            groupId = "expenses"
        ),
        CalculatorInputDefinition(
            id = "food",
            label = "Food",
            unit = usd,
            initialValue = BigDecimal("350"),
            minimum = BigDecimal.ZERO,
            inputType = CalculatorInputType.DECIMAL,
            groupId = "expenses"
        ),
        CalculatorInputDefinition(
            id = "other_expenses",
            label = "Other expenses",
            unit = usd,
            initialValue = BigDecimal("200"),
            minimum = BigDecimal.ZERO,
            inputType = CalculatorInputType.DECIMAL,
            groupId = "expenses"
        )
    ),
    customExpenseConfiguration = CalculatorCustomExpenseConfiguration(
        groupId = "expenses",
        idPrefix = "custom_expense",
        namePrefix = "Expense",
        addButtonLabel = "Add expense",
        namePlaceholder = "Expense name",
        amountPlaceholder = "Monthly amount",
        unit = usd,
        minimum = BigDecimal.ZERO,
        inputType = CalculatorInputType.DECIMAL
    ),
    calculation = CalculatorDefinition(
        steps = listOf(
            CalculatorStep(
                resultId = "total_expenses",
                operation = CalculatorOperation.ADD,
                inputGroupId = "expenses",
                resultUnit = usd
            ),
            CalculatorStep(
                resultId = "monthly_buffer",
                operation = CalculatorOperation.SUBTRACT,
                resultUnit = usd,
                leftValueId = "monthly_budget",
                rightValueId = "total_expenses"
            )
        ),
        primaryResult = CalculatorResultDefinition(
            id = "monthly_buffer",
            label = "Monthly financial buffer (remaining budget)"
        ),
        secondaryResults = listOf(
            CalculatorResultDefinition(
                id = "total_expenses",
                label = "Total monthly expenses"
            )
        ),
        interpretationRules = listOf(
            CalculatorInterpretationRule(
                comparison = CalculatorComparison.LESS_THAN,
                threshold = BigDecimal.ZERO,
                tone = CalculatorResultTone.WARNING,
                message = "These expenses exceed the available monthly budget. Review or adjust the amounts."
            ),
            CalculatorInterpretationRule(
                comparison = CalculatorComparison.GREATER_THAN_OR_EQUAL,
                threshold = BigDecimal.ZERO,
                tone = CalculatorResultTone.POSITIVE,
                message = "Based on these entries, some of the monthly budget remains unassigned."
            )
        ),
        breakdown = CalculatorBreakdownDefinition(
            title = "Expense breakdown",
            segmentInputGroupId = "expenses"
        ),
        budgetBar = CalculatorBudgetBarDefinition(
            title = "Monthly budget",
            availableValueId = "monthly_budget",
            expensesValueId = "total_expenses",
            remainingValueId = "monthly_buffer",
            expensesLabel = "Total monthly expenses",
            remainingLabel = "Remaining budget"
        )
    ),
    sampleDataDisclaimer = "Illustrative example values only. These amounts are not verified real-world costs."
)
