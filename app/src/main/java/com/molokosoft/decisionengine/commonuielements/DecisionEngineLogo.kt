package com.molokosoft.decisionengine.commonuielements

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.molokosoft.decisionengine.R
import kotlin.random.Random

internal val LocalDecisionEngineLogoOuterTopPadding = staticCompositionLocalOf { 0.dp }

@Composable
internal fun decisionEngineLogoSize(): Dp {
    val screen = LocalConfiguration.current
    return minOf(screen.screenWidthDp.dp * 0.5f, screen.screenHeightDp.dp * 0.3f)
}

@Composable
internal fun decisionEngineLogoTopPadding(): Dp {
    val statusBarHeight = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
    return (statusBarHeight - LocalDecisionEngineLogoOuterTopPadding.current).coerceAtLeast(0.dp) + 32.dp
}

@Composable
fun DecisionEngineLogo(
    modifier: Modifier = Modifier,
    compassLike: Boolean = false,
    alignToNorth: Boolean = false,
    imageModifier: Modifier = Modifier,
    onCompassAligned: (() -> Unit)? = null
) {
    val logoSize = decisionEngineLogoSize()
    val logoRotation = remember(alignToNorth) {
        Animatable(if (alignToNorth) 180f else 0f)
    }
    
    val currentOnCompassAligned = rememberUpdatedState(onCompassAligned)

    LaunchedEffect(compassLike, alignToNorth) {
        if (compassLike) {
            val nextDirection = if (alignToNorth) {
                0f
            } else {
                logoRotation.value + Random.nextFloat() * 180f - 90f
            }

            logoRotation.animateTo(
                targetValue = nextDirection,
                animationSpec = spring(
                    dampingRatio = 0.28f,
                    stiffness = 40f
                )
            )

            currentOnCompassAligned.value?.invoke()
        }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(decisionEngineLogoTopPadding()))
        DecisionEngineLogoImage(
            modifier = Modifier
                .size(logoSize)
                .then(imageModifier)
                .rotate(if (compassLike) logoRotation.value else 0f)
        )
        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
internal fun DecisionEngineLogoImage(modifier: Modifier = Modifier) {
    Image(
        painter = painterResource(id = R.drawable.decisionenginelogonew),
        contentDescription = null,
        modifier = modifier
    )
}
