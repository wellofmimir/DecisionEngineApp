package com.molokosoft.decisionengine.premiumfeatures.roadmaptosuccess

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.molokosoft.decisionengine.welcomescreen.WelcomeScreenContent

@Composable
fun RoadmapWelcomeScreen(
    modifier: Modifier = Modifier,
    onContinueClicked: () -> Unit
) {
    WelcomeScreenContent(
        title = "Your Roadmap To ",
        titleAccent = "Success",
        description = "Turn your decision into a plan.\nWork through short missions to prepare for your next steps.",
        buttonText = "Start Missions",
        modifier = modifier,
        onContinueClicked = onContinueClicked
    )
}
