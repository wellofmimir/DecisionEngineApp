package com.molokosoft.decisionengine.premiumfeatures.roadmaptosuccess.common

import android.media.MediaPlayer
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.molokosoft.decisionengine.R
import com.molokosoft.decisionengine.commonuielements.DecisionEngineLogo
import com.molokosoft.decisionengine.commonuielements.buttons.ActionButtonWithSecondaryText
import com.molokosoft.decisionengine.commonuielements.decisionEngineLogoSize
import com.molokosoft.decisionengine.commonuielements.decisionEngineLogoTopPadding
import com.molokosoft.decisionengine.theme.LocalAppTypography
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val REVEAL_DURATION_MS = 500
private const val REVEAL_INTERVAL_MS = 700
private const val NORTH_ROTATION = 1440f
private const val SPIN_OVERSHOOT_DEGREES = 32f
private val SpinDeceleration = Easing { progress -> progress * (2f - progress) }

@Composable
fun MissionSuccessScreen(
    title: String,
    text: String,
    onContinue: () -> Unit,
    modifier: Modifier = Modifier
) {
    val typography = LocalAppTypography.current
    val context = LocalContext.current
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    var revealStage by rememberSaveable(title, text) { mutableIntStateOf(0) }
    var cheerPlayer by remember { mutableStateOf<MediaPlayer?>(null) }
    val logoTravel = remember(title, text) { Animatable(if (revealStage == 0) 1f else 0f) }
    val logoCenterFraction = remember(title, text) { Animatable(if (revealStage == 0) 1f else 0f) }
    val logoRotation = remember(title, text) {
        Animatable(if (revealStage == 0) 0f else NORTH_ROTATION)
    }

    DisposableEffect(context, title, text) {
        val player = if (revealStage == 0) {
            runCatching { MediaPlayer.create(context, R.raw.mission_success_cheer) }.getOrNull()
        } else {
            null
        }
        cheerPlayer = player
        onDispose { player?.release() }
    }

    LaunchedEffect(title, text) {
        if (revealStage == 0) {
            coroutineScope {
                launch {
                    logoTravel.animateTo(
                        targetValue = 0f,
                        animationSpec = tween(850, easing = LinearOutSlowInEasing)
                    )
                }
                logoRotation.animateTo(
                    targetValue = NORTH_ROTATION + SPIN_OVERSHOOT_DEGREES,
                    animationSpec = tween(1900, easing = SpinDeceleration)
                )
                // Start the compass swing at the turning point of the spin.
                logoRotation.animateTo(
                    targetValue = NORTH_ROTATION,
                    animationSpec = spring(dampingRatio = 0.28f, stiffness = 110f),
                    initialVelocity = 0f
                )
            }
            if (lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
                runCatching { cheerPlayer?.start() }
            }
            logoCenterFraction.animateTo(0f, animationSpec = tween(650))
            revealStage = 1
        }
        val durationScale = coroutineContext[MotionDurationScale]?.scaleFactor ?: 1f
        while (revealStage < 3) {
            delay((REVEAL_INTERVAL_MS * durationScale).toLong())
            revealStage++
        }
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .clipToBounds()
            .background(Color.White)
    ) {
        val logoSize = decisionEngineLogoSize()
        val logoTop = decisionEngineLogoTopPadding()
        val logoCenterOffset = ((maxHeight - logoSize) / 2f - logoTop).coerceAtLeast(0.dp)
        val logoStartOffset = (maxHeight - logoTop - logoCenterOffset).coerceAtLeast(0.dp)

        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            DecisionEngineLogo(
                imageModifier = Modifier.graphicsLayer {
                    translationY = logoTravel.value * logoStartOffset.toPx() +
                        logoCenterFraction.value * logoCenterOffset.toPx()
                    rotationZ = logoRotation.value
                }
            )

            BoxWithConstraints(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .heightIn(min = maxHeight),
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Spacer(modifier = Modifier.height(16.dp))

                        AnimatedVisibility(visible = revealStage >= 1, enter = successReveal()) {
                            Text(
                                text = title,
                                modifier = Modifier
                                    .padding(horizontal = 24.dp)
                                    .semantics { heading() },
                                style = typography.titleLarge,
                                fontWeight = FontWeight.SemiBold,
                                textAlign = TextAlign.Center,
                                color = Color.Black
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        AnimatedVisibility(visible = revealStage >= 2, enter = successReveal()) {
                            Text(
                                text = text,
                                modifier = Modifier.padding(horizontal = 24.dp),
                                style = typography.bodyLarge,
                                textAlign = TextAlign.Center,
                                color = Color.Black
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                    }

                    AnimatedVisibility(visible = revealStage >= 3, enter = successReveal()) {
                        ActionButtonWithSecondaryText(
                            actionText = "Continue",
                            onAction = onContinue,
                            secondaryText = "",
                            onSecondaryAction = null,
                            modifier = Modifier.padding(bottom = 16.dp)
                        )
                    }
                }
            }
        }
    }
}

private fun successReveal() = fadeIn(tween(REVEAL_DURATION_MS)) + slideInVertically(
    animationSpec = tween(REVEAL_DURATION_MS),
    initialOffsetY = { it / 4 }
)
