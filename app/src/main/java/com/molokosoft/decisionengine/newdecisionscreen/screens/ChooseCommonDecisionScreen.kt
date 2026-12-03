package com.molokosoft.decisionengine.newdecisionscreen.screens

import com.molokosoft.decisionengine.commonuielements.DecisionEngineLogo

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.Image
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.molokosoft.decisionengine.commonclasses.DecisionCategory
import com.molokosoft.decisionengine.commonuielements.getLogo
import com.molokosoft.decisionengine.theme.LocalAppTypography
import kotlin.math.cos
import kotlin.math.sin

data class CommonDecision(
    val label: String,
    val title: String,
    val category: DecisionCategory,
    val explanation: String,
    val exampleOptions: List<String>,
    val tileColor: Color
)

private object CommonDecisionTilePalette {
    val university = Color(0xFF6FA8DC)
    val career = Color(0xFFFFAA6C)
    val home = Color(0xFF77C9A5)
    val car = Color(0xFFAC93D3)
    val course = Color(0xFFEF8EA5)
    val travel = Color(0xFF5DBFC1)
    val ownDecision = Color(0xFFFFD166)
}

@Composable
fun ChooseCommonDecisionScreen(
    onDecisionSelected: (CommonDecision) -> Unit,
    onBackClicked: () -> Unit,
    modifier: Modifier = Modifier
) {
    val typography = LocalAppTypography.current

    val choices = listOf(
        CommonDecision(
            "Choose a\nuniversity", "Which university should I choose?", DecisionCategory.EDUCATION,
            "Compare universities by the subjects they offer, cost, location, campus life, and the support available to you.",
            listOf("University of Munich", "Berlin Tech", "University of Vienna"),
            CommonDecisionTilePalette.university
        ),
        CommonDecision(
            "Choose a\ncareer", "Which career should I pursue?", DecisionCategory.CAREER,
            "Explore career paths by considering your interests, strengths, work environment, and long-term goals.",
            listOf("Software engineer", "Product designer", "Teacher"),
            CommonDecisionTilePalette.career
        ),
        CommonDecision(
            "Find a\nplace to live", "Where should I live?", DecisionCategory.HOME,
            "Weigh rent, commute, space, neighborhood, and the kind of daily life you want.",
            listOf("Stay where I live", "Move closer to work", "Share an apartment"),
            CommonDecisionTilePalette.home
        ),
        CommonDecision(
            "Choose a\ncar", "Which car should I buy?", DecisionCategory.SHOPPING,
            "Compare your options by price, reliability, running costs, practicality, and environmental impact.",
            listOf("Buy a new car", "Buy a used car", "Keep my current car"),
            CommonDecisionTilePalette.car
        ),
        CommonDecision(
            "Choose a\ncourse", "What should I study?", DecisionCategory.EDUCATION,
            "Find a subject that fits your interests, strengths, preferred learning style, and future plans.",
            listOf("Computer science", "Psychology", "Business"),
            CommonDecisionTilePalette.course
        ),
        CommonDecision(
            "Travel", "Where should I travel?", DecisionCategory.TRAVEL,
            "Choose a destination by balancing your budget, travel time, activities, climate, and travel style.",
            listOf("Japan", "Portugal", "Iceland"),
            CommonDecisionTilePalette.travel
        ),
        CommonDecision(
            "My own\ndecision", "Which option should I choose?", DecisionCategory.OTHER,
            "Use this for a decision that does not fit the other categories. Compare the alternatives based on what matters most to you.",
            listOf("Option A", "Option B", "Option C"),
            CommonDecisionTilePalette.ownDecision
        )
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 72.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            DecisionEngineLogo()
            Text(
                text = "What are you deciding?",
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
                textAlign = TextAlign.Center,
                fontSize = typography.titleLarge.fontSize,
                fontWeight = FontWeight.SemiBold,
                color = Color.Black
            )
            Text(
                text = "Choose a common decision to get started.",
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
                textAlign = TextAlign.Center,
                fontSize = typography.bodyLarge.fontSize,
                color = Color.Black
            )
            Spacer(modifier = Modifier.height(20.dp))

            CommonDecisionRow(
                choices = choices.take(2),
                rowIndex = 0,
                leadingEmptySlots = 0.5f,
                trailingEmptySlots = 0.5f,
                onDecisionSelected = onDecisionSelected
            )
            CommonDecisionRow(
                choices = choices.drop(2).take(3),
                rowIndex = 1,
                onDecisionSelected = onDecisionSelected
            )
            CommonDecisionRow(
                choices = choices.drop(5),
                rowIndex = 2,
                leadingEmptySlots = 0.5f,
                trailingEmptySlots = 0.5f,
                onDecisionSelected = onDecisionSelected
            )
        }

        Text(
            text = "Back",
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 16.dp)
                .clickable(onClick = onBackClicked),
            textAlign = TextAlign.Center,
            fontSize = typography.titleSmall.fontSize,
            color = Color.Black,
            textDecoration = TextDecoration.Underline
        )
    }

}

private fun createGearShape(rotationDegrees: Float): Shape =
    GenericShape { size, _ ->
        val teeth = 7
        val pitch = (2f * Math.PI.toFloat()) / teeth
        val rotation = rotationDegrees * Math.PI.toFloat() / 180f
        val centerX = size.width / 2f
        val centerY = size.height / 2f
        val rootRadius = size.minDimension * 0.4f
        val outerRadius = size.minDimension * 0.5f
        val toothProfile = listOf(
            -0.5f to rootRadius,
            -0.34f to rootRadius,
            -0.25f to outerRadius,
            0.25f to outerRadius,
            0.34f to rootRadius,
            0.5f to rootRadius
        )
        var isFirstPoint = true

        repeat(teeth) { tooth ->
            toothProfile.forEach { (angleOffset, radius) ->
                val angle = tooth * pitch + angleOffset * pitch + rotation
                val x = centerX + cos(angle) * radius
                val y = centerY + sin(angle) * radius
                if (isFirstPoint) {
                    moveTo(x, y)
                    isFirstPoint = false
                } else {
                    lineTo(x, y)
                }
            }
        }
        close()
    }

@Composable
private fun CommonDecisionRow(
    choices: List<CommonDecision>,
    rowIndex: Int,
    leadingEmptySlots: Float = 0f,
    trailingEmptySlots: Float = 0f,
    onDecisionSelected: (CommonDecision) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .offset(y = (-16 * rowIndex).dp)
            .padding(horizontal = 8.dp),
        horizontalArrangement = Arrangement.Center
    ) {
        if (leadingEmptySlots > 0) {
            Spacer(modifier = Modifier.weight(leadingEmptySlots))
        }
        choices.forEachIndexed { index, choice ->
            CommonDecisionTile(
                choice = choice,
                rotationDegrees = -90f,
                rotationDirection = if ((rowIndex + index) % 2 == 0) 1f else -1f,
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 1.dp)
                    .aspectRatio(1f),
                onClick = { onDecisionSelected(choice) }
            )
        }
        if (trailingEmptySlots > 0) {
            Spacer(modifier = Modifier.weight(trailingEmptySlots))
        }
    }
}

@Composable
private fun CommonDecisionTile(
    choice: CommonDecision,
    rotationDegrees: Float,
    rotationDirection: Float,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val typography = LocalAppTypography.current
    val shape = remember(rotationDegrees) { createGearShape(rotationDegrees) }
    val gearRotation by rememberInfiniteTransition(label = "gearRotation")
        .animateFloat(
            initialValue = 0f,
            targetValue = 360f * rotationDirection,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = 8000,
                    easing = LinearEasing
                ),
                repeatMode = RepeatMode.Restart
            ),
            label = "gearRotation"
        )
    val categoryColor = choice.tileColor
    val contentColor = Color.Black

    Box(
        modifier = modifier.clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { rotationZ = gearRotation }
                .shadow(4.dp, shape)
                .clip(shape)
                .background(categoryColor)
                .border(2.dp, Color.White, shape)
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp, vertical = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Image(
                painter = painterResource(id = getLogo(choice.category)),
                contentDescription = null,
                modifier = Modifier.size(28.dp),
                colorFilter = ColorFilter.tint(contentColor)
            )
            Spacer(modifier = Modifier.height(1.dp))
            Text(
                text = choice.label,
                textAlign = TextAlign.Center,
                fontSize = typography.titleSmall.fontSize * 0.82f,
                lineHeight = typography.titleSmall.fontSize * 0.86f,
                fontWeight = FontWeight.SemiBold,
                color = contentColor
            )
        }
    }
}
