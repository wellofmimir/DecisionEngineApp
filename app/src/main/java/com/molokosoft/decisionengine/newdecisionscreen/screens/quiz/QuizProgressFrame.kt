package com.molokosoft.decisionengine.newdecisionscreen.screens.quiz

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import com.molokosoft.decisionengine.commonuielements.decisionEngineLogoTopPadding
import com.molokosoft.decisionengine.newdecisionscreen.viewmodel.QuizProgress
import com.molokosoft.decisionengine.theme.DecisionBlue
import com.molokosoft.decisionengine.theme.DecisionBlueLight
import com.molokosoft.decisionengine.theme.DecisionBlueMedium

@Composable
internal fun QuizProgressFrame(
    progress: QuizProgress,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val progressTopPadding = decisionEngineLogoTopPadding() - 16.dp
    Box(modifier = modifier.fillMaxSize()) {
        content()
        Canvas(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = progressTopPadding)
                .fillMaxWidth(0.75f)
                .height(6.dp)
                .semantics {
                    contentDescription = "Quiz progress"
                    stateDescription = "Question ${progress.questionIndex + 1} of ${progress.questionCount}"
                }
        ) {
            val stepWidth = size.width / progress.questionCount
            val gap = minOf(4.dp.toPx(), stepWidth * 0.25f)
            for (index in 0 until progress.questionCount) {
                val color = when {
                    index < progress.questionIndex -> DecisionBlueMedium
                    index == progress.questionIndex -> DecisionBlue
                    else -> DecisionBlueLight
                }
                drawRoundRect(
                    color = color,
                    topLeft = Offset(index * stepWidth + gap / 2f, 0f),
                    size = Size(stepWidth - gap, size.height),
                    cornerRadius = CornerRadius(size.height / 2f)
                )
            }
        }
    }
}
