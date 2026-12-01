package com.molokosoft.decisionengine.newdecisionscreen.screens.quiz

import com.molokosoft.decisionengine.commonuielements.DecisionEngineLogo
import com.molokosoft.decisionengine.commonuielements.buttons.ActionButtonWithSecondaryText

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf

import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import com.molokosoft.decisionengine.theme.DecisionBlue
import com.molokosoft.decisionengine.theme.DecisionBlueLight
import com.molokosoft.decisionengine.theme.DecisionBlueMediumLight

import com.molokosoft.decisionengine.theme.LocalAppTypography
import kotlin.math.roundToInt
import kotlin.random.Random

@Composable
fun SliderTile(
    text: String,
    score: Float,
    onValueChange: (score: Float) -> Unit,
    minValue: Int = 1,
    maxValue: Int = 10,
    step: Int = 1,
    minLabel: String = "Not Important",
    maxLabel: String = "Very Important",
    isVertical: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val typography =
        LocalAppTypography.current

    if (isVertical) {
        Column(
            modifier = modifier
                .height(256.dp)
                .fillMaxWidth(0.9f)
                .shadow(
                    elevation = 2.dp,
                    shape = RoundedCornerShape(4.dp)
                )
                .clip(RoundedCornerShape(4.dp))
                .background(
                    color = DecisionBlueLight,
                    shape = RoundedCornerShape(4.dp)
                )
                .border(
                    width = 1.dp,
                    color = DecisionBlueLight,
                    shape = RoundedCornerShape(4.dp)
                )
                .padding(vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = maxValue.toString(),
                    fontSize = typography.titleSmall.fontSize * 1.25f,
                    color = Color.Black
                )
                Text(
                    text = maxLabel,
                    fontSize = typography.labelSmall.fontSize,
                    color = Color.DarkGray
                )
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Slider(
                    modifier = Modifier
                        .width(160.dp)
                        .rotate(270f),
                    value = score,
                    onValueChange = { value ->
                        val snappedValue = if (step > 0) {
                            minValue + ((value - minValue) / step).roundToInt() * step
                        } else {
                            value.roundToInt()
                        }
                        onValueChange(snappedValue.toFloat())
                    },
                    valueRange = minValue.toFloat()..maxValue.toFloat(),
                    steps = if (step > 0) {
                        ((maxValue - minValue) / step - 1).coerceAtLeast(0)
                    } else 0,
                    colors = SliderDefaults.colors(
                        thumbColor = Color.Black,
                        activeTrackColor = DecisionBlue,
                        inactiveTrackColor = DecisionBlueMediumLight,
                        activeTickColor = Color.Black,
                        inactiveTickColor = Color.White
                    )
                )

                Text(
                    text = score.toInt().toString(),
                    modifier = Modifier.align(Alignment.CenterEnd),
                    textAlign = TextAlign.Center,
                    color = Color.Black,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = typography.titleSmall.fontSize * 1.75f
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = minValue.toString(),
                    fontSize = typography.titleSmall.fontSize * 1.25f,
                    color = Color.Black
                )
                Text(
                    text = minLabel,
                    fontSize = typography.labelSmall.fontSize,
                    color = Color.DarkGray
                )
            }
        }
    } else {
    Row(
        modifier = modifier
            .height(96.dp)
            .fillMaxWidth(0.9f)
            .shadow(
                elevation = 2.dp,
                shape = RoundedCornerShape(4.dp)
            )
            .background(
                color = DecisionBlueLight,
                shape = RoundedCornerShape(4.dp)
            )
            .border(
                width = 1.dp,
                color = DecisionBlueLight,
                shape = RoundedCornerShape(4.dp)
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ){
        Spacer(
            modifier = Modifier
                .width(16.dp)
        )

        Column(
            modifier = Modifier
                .weight(1.5f),
            horizontalAlignment = Alignment.CenterHorizontally
        ){
            Slider(
                modifier = Modifier
                    .fillMaxWidth(),
                value = score,
                onValueChange = { value ->
                    val snappedValue = if (step > 0) {
                        minValue + ((value - minValue) / step).roundToInt() * step
                    } else {
                        value.roundToInt()
                    }
                    onValueChange(snappedValue.toFloat())
                },
                valueRange = minValue.toFloat()..maxValue.toFloat(),
                steps = if (step > 0) {
                    ((maxValue - minValue) / step - 1).coerceAtLeast(0)
                } else 0,
                colors = SliderDefaults.colors(
                    thumbColor = Color.Black,
                    activeTrackColor = DecisionBlue,
                    inactiveTrackColor = DecisionBlueMediumLight,
                    activeTickColor = Color.Black,
                    inactiveTickColor = Color.White
                )
            )

            Spacer(
                modifier = Modifier
                    .width(8.dp)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = buildAnnotatedString {
                        withStyle(
                            SpanStyle(
                                fontSize = typography.titleSmall.fontSize * 1.25f
                            )
                        ) {
                            append(minValue.toString())
                        }

                        append("\n")

                        withStyle(
                            SpanStyle(
                                fontSize = typography.labelSmall.fontSize,
                                color = Color.DarkGray
                            )
                        ) {
                            append(minLabel)
                        }
                    },
                    textAlign = TextAlign.Start,
                    color = Color.Black,
                    lineHeight = 10.sp,
                    modifier = Modifier
                        .weight(1f)
                )

                Text(
                    text = score.toInt().toString(),
                    textAlign = TextAlign.Center,
                    color = Color.Black,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = typography.titleSmall.fontSize * 1.75f
                )

                Text(
                    text = buildAnnotatedString {
                        withStyle(
                            SpanStyle(
                                fontSize = typography.titleSmall.fontSize * 1.25f
                            )
                        ) {
                            append(maxValue.toString())
                        }

                        append("\n")

                        withStyle(
                            SpanStyle(
                                fontSize = typography.labelSmall.fontSize,
                                color = Color.DarkGray
                            )
                        ) {
                            append(maxLabel)
                        }
                    },
                    textAlign = TextAlign.End,
                    color = Color.Black,
                    lineHeight = 10.sp,
                    modifier = Modifier
                        .weight(1f)
                )
            }
        }

        Spacer(
            modifier = Modifier
                .width(8.dp)
        )
    }
    }
}

@Composable
fun SliderScreen(
    question: String,
    minValue: Int = 1,
    maxValue: Int = 10,
    step: Int = 1,
    minLabel: String = "Not Important",
    maxLabel: String = "Very Important",
    onNextClicked: (value: Int) -> Unit,
    onBackClicked: () -> Unit,
    modifier: Modifier = Modifier
) {
    val typography = LocalAppTypography.current
    val isVertical = remember(question) { Random.nextBoolean() }
    var score by remember(minValue, maxValue, step) {
        mutableFloatStateOf(
            (minValue + (((maxValue - minValue) / 2f / step.coerceAtLeast(1)).roundToInt() * step.coerceAtLeast(1)))
                .coerceIn(minValue, maxValue)
                .toFloat()
        )
    }

    Column(
        modifier = modifier
            .background(color = Color.White)
            .fillMaxWidth(),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.CenterHorizontally
    ){
        DecisionEngineLogo()

        Text(
            text = question,
            textAlign = TextAlign.Center,
            fontSize = typography.titleMedium.fontSize,
            color = Color.Black
        )

        Spacer(
            modifier = Modifier
                .height(if (isVertical) 16.dp else 64.dp)
        )

        SliderTile(
            modifier = Modifier
                .heightIn(128.dp, 256.dp)
                .fillMaxWidth()
                .padding(horizontal = 2.dp),
            text = question,
            score = score,
            onValueChange = { it ->
                score = it
            },
            minValue = minValue,
            maxValue = maxValue,
            step = step,
            minLabel = minLabel,
            maxLabel = maxLabel,
            isVertical = isVertical
        )

        Spacer(
            modifier = Modifier
                .weight(1f)
        )

        Spacer(
            modifier = Modifier
                .height(16.dp)
        )

        ActionButtonWithSecondaryText(
            actionText = "Done",
            onAction = { onNextClicked(score.roundToInt()) },
            secondaryText = "Back",
            onSecondaryAction = onBackClicked
        )

        Spacer(
            modifier = Modifier
                .height(16.dp)
        )
    }
}
