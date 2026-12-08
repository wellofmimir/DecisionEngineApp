package com.molokosoft.decisionengine.commonuielements

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.molokosoft.decisionengine.R
import kotlin.random.Random

@Composable
fun DecisionEngineLogo(
    modifier: Modifier = Modifier,
    compassLike: Boolean = false,
    alignToNorth: Boolean = false,
    onCompassAligned: (() -> Unit)? = null
) {
    val logoSize = LocalConfiguration.current.screenWidthDp.dp * 0.5f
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
        Spacer(modifier = Modifier.height(64.dp))
        DecisionEngineLogoImage(
            modifier = Modifier
                .size(logoSize)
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
