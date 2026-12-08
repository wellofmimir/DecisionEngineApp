package com.molokosoft.decisionengine.premiumfeatures.roadmaptosuccess.common

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.molokosoft.decisionengine.theme.DecisionBlue
import com.molokosoft.decisionengine.theme.DecisionBlueLight
import com.molokosoft.decisionengine.theme.LocalAppTypography

@Composable
fun RoadmapMissionHeader(
    missionNumber: Int,
    title: String,
    description: String,
    @DrawableRes iconResource: Int,
    modifier: Modifier = Modifier
) {
    val typography = LocalAppTypography.current

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(DecisionBlueLight),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(iconResource),
                contentDescription = null,
                colorFilter = ColorFilter.tint(DecisionBlue),
                modifier = Modifier.size(36.dp)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Mission $missionNumber",
            fontSize = typography.titleSmall.fontSize,
            fontWeight = FontWeight.SemiBold,
            color = DecisionBlue
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = title,
            textAlign = TextAlign.Center,
            fontSize = typography.titleLarge.fontSize,
            lineHeight = typography.titleLarge.fontSize * 1.1f,
            fontWeight = FontWeight.SemiBold,
            color = Color.Black
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = description,
            textAlign = TextAlign.Center,
            fontSize = typography.bodyLarge.fontSize,
            color = Color.Black
        )
    }
}

@Composable
fun MissionWhyItMattersCard(
    missionId: String,
    explanation: String,
    modifier: Modifier = Modifier
) {
    val typography = LocalAppTypography.current
    var isExpanded by rememberSaveable(missionId) { mutableStateOf(false) }
    val shape = RoundedCornerShape(16.dp)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(DecisionBlueLight, shape)
            .border(1.dp, DecisionBlue.copy(alpha = 0.3f), shape)
            .clickable(role = Role.Button) { isExpanded = !isExpanded }
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Why this mission matters",
                fontSize = typography.titleSmall.fontSize,
                fontWeight = FontWeight.SemiBold,
                color = DecisionBlue
            )
            Text(
                text = if (isExpanded) "−" else "+",
                fontSize = 24.sp,
                lineHeight = 24.sp,
                fontWeight = FontWeight.Medium,
                color = DecisionBlue
            )
        }

        AnimatedVisibility(visible = isExpanded) {
            Text(
                text = explanation,
                modifier = Modifier.padding(top = 12.dp),
                fontSize = typography.bodyLarge.fontSize,
                color = Color.Black
            )
        }
    }
}

@Composable
fun MissionProgressIndicator(
    completedCount: Int,
    applicableCount: Int,
    modifier: Modifier = Modifier
) {
    val typography = LocalAppTypography.current
    val progress = if (applicableCount == 0) 0f
        else completedCount.toFloat() / applicableCount.toFloat()
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        label = "mission-progress"
    )

    Box(
        modifier = modifier.size(176.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(160.dp)) {
            val strokeWidth = 12.dp.toPx()
            drawArc(
                color = DecisionBlueLight,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )
            if (animatedProgress > 0f) {
                drawArc(
                    color = DecisionBlue,
                    startAngle = -90f,
                    sweepAngle = 360f * animatedProgress,
                    useCenter = false,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )
            }
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "$completedCount / $applicableCount",
                fontSize = typography.titleMedium.fontSize,
                fontWeight = FontWeight.SemiBold,
                color = Color.Black
            )
            Text(
                text = "${(animatedProgress * 100).toInt()}%",
                fontSize = typography.titleLarge.fontSize,
                fontWeight = FontWeight.Bold,
                color = DecisionBlue
            )
            Text(
                text = "complete",
                fontSize = typography.bodySmall.fontSize,
                color = Color.DarkGray
            )
        }
    }
}
