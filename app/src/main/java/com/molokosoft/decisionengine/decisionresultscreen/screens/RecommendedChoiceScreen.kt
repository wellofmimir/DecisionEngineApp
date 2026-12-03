package com.molokosoft.decisionengine.decisionresultscreen.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.molokosoft.decisionengine.commonuielements.buttons.ActionButtonWithSecondaryText
import com.molokosoft.decisionengine.repositories.model.OptionAnalysis
import com.molokosoft.decisionengine.theme.DecisionBlueLight
import com.molokosoft.decisionengine.theme.DecisionGreen
import com.molokosoft.decisionengine.theme.HardReverseRed
import com.molokosoft.decisionengine.theme.LocalAppTypography
import com.molokosoft.decisionengine.theme.MostChosenGreen
import com.molokosoft.decisionengine.theme.Orange
import kotlinx.coroutines.delay

private const val REVEAL_DURATION_MS = 700

private fun confidenceColorAt(progress: Float): Color {
    val firstStop = 1f / 3f
    val secondStop = 2f / 3f

    return when {
        progress < firstStop -> lerp(HardReverseRed, Orange, progress / firstStop)
        progress < secondStop -> lerp(
            Orange,
            DecisionGreen,
            (progress - firstStop) / (secondStop - firstStop)
        )
        else -> lerp(
            DecisionGreen,
            MostChosenGreen,
            (progress - secondStop) / (1f - secondStop)
        )
    }
}

@Composable
fun RecommendedChoiceScreen(
    modifier: Modifier = Modifier,
    optionAnalyses: List<OptionAnalysis>,
    onContinueButtonText: String,
    onContinueClicked: () -> Unit
) {
    val typography = LocalAppTypography.current
    val bestOption = optionAnalyses.first()
    val confidence = bestOption.weightedScoreAsPercentage().coerceIn(0, 100)
    val logoSize = LocalConfiguration.current.screenWidthDp.dp * 0.5f
    val progress = remember { Animatable(0f) }
    var showBestOptionTitle by remember { mutableStateOf(false) }
    var showBestOption by remember { mutableStateOf(false) }
    var showContinueButton by remember { mutableStateOf(false) }
    val confidenceColor = confidenceColorAt(progress.value)

    LaunchedEffect(bestOption.name, confidence) {
        progress.snapTo(0f)
        showBestOptionTitle = false
        showBestOption = false
        showContinueButton = false

        progress.animateTo(
            targetValue = confidence / 100f,
            animationSpec = tween(durationMillis = 1800)
        )
        showBestOptionTitle = true
        delay(REVEAL_DURATION_MS.toLong())
        showBestOption = true
        delay(REVEAL_DURATION_MS.toLong())
        showContinueButton = true
    }

    Column(
        modifier = modifier
            .background(Color.White)
            .fillMaxWidth(),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(64.dp))

        Box(
            modifier = Modifier.size(logoSize),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val strokeWidth = 14.dp.toPx()
                val arcTopLeft = Offset(strokeWidth / 2f, strokeWidth / 2f)
                val arcSize = Size(
                    width = size.width - strokeWidth,
                    height = size.height - strokeWidth
                )

                drawArc(
                    color = DecisionBlueLight,
                    startAngle = -90f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = arcTopLeft,
                    size = arcSize,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )
                drawArc(
                    color = confidenceColor,
                    startAngle = -90f,
                    sweepAngle = 360f * progress.value,
                    useCenter = false,
                    topLeft = arcTopLeft,
                    size = arcSize,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "${(progress.value * 100).toInt()}%",
                    fontSize = typography.titleLarge.fontSize * 2f,
                    fontWeight = FontWeight.Bold,
                    color = confidenceColor
                )
                Text(
                    text = "Confidence",
                    fontSize = typography.titleSmall.fontSize,
                    color = Color.Black
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        AnimatedVisibility(
            visible = showBestOptionTitle,
            enter = fadeIn(tween(500)) + slideInVertically(
                animationSpec = tween(500),
                initialOffsetY = { it / 4 }
            )
        ) {
            Text(
                text = "Your Best Option",
                textAlign = TextAlign.Center,
                fontSize = typography.titleLarge.fontSize,
                fontWeight = FontWeight.SemiBold,
                color = Color.Black
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        AnimatedVisibility(
            visible = showBestOption,
            enter = fadeIn(tween(500)) + slideInVertically(
                animationSpec = tween(500),
                initialOffsetY = { it / 4 }
            )
        ) {
            Text(
                text = bestOption.name,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                textAlign = TextAlign.Center,
                fontSize = typography.titleLarge.fontSize * 1.5f,
                lineHeight = typography.titleLarge.lineHeight * 1.5f,
                fontWeight = FontWeight.SemiBold,
                color = Color.Black
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        AnimatedVisibility(
            visible = showContinueButton,
            enter = fadeIn(tween(500)) + slideInVertically(
                animationSpec = tween(500),
                initialOffsetY = { it / 3 }
            )
        ) {
            ActionButtonWithSecondaryText(
                actionText = onContinueButtonText,
                onAction = onContinueClicked,
                secondaryText = "",
                onSecondaryAction = null,
                secondaryTextSpacing = 0.dp,
                secondaryTextDecoration = null
            )
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}
