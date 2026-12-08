package com.molokosoft.decisionengine.homescreen

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.unit.dp
import androidx.compose.material3.Text
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.runtime.getValue
import androidx.compose.runtime.*
import kotlinx.coroutines.delay
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Alignment
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import com.molokosoft.decisionengine.R
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.sp
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.style.TextAlign
import com.molokosoft.decisionengine.commonuielements.dialogs.RestoreKeyDialog
import com.molokosoft.decisionengine.database.relation.DecisionCompleteRelation


import com.molokosoft.decisionengine.theme.LocalAppTypography
import com.molokosoft.decisionengine.homescreen.buttons.NewDecisionButton
import com.molokosoft.decisionengine.homescreen.dialogs.EnterUsernameDialog
import com.molokosoft.decisionengine.homescreen.dialogs.MotivationalQuoteDialog
import com.molokosoft.decisionengine.homescreen.dialogs.ReadArticleDialog
import com.molokosoft.decisionengine.homescreen.viewmodel.HomeScreenViewModel
import com.molokosoft.decisionengine.theme.DecisionBlueLight

private const val HOME_GREETING_DELAY_MS = 400L
private const val HOME_GREETING_LINE_ENTER_MS = 280
private const val HOME_GREETING_LINE_GAP_MS = 180L

@Composable
fun Home(
    modifier: Modifier = Modifier,
    onClicked: () -> Unit,
    onViewHistoryRequested: () -> Unit,
    onSettingsHistoryClicked: () -> Unit,
    onShowOldDecisionClicked: (oldDecision: DecisionCompleteRelation) -> Unit,
    homeScreenViewModel: HomeScreenViewModel,
    showMotivationalQuote: Boolean = false
){
    val overview = homeScreenViewModel.decisionOverview.collectAsState().value
    if (overview == null) {
        Box(
            modifier = modifier.fillMaxSize().background(Color.White),
            contentAlignment = Alignment.Center
        ) {
            Text("Loading…", color = Color.Black)
        }
        return
    }

    val typography = LocalAppTypography.current
    val verticalScroll = rememberScrollState()

    val restoreKey by remember { mutableStateOf(homeScreenViewModel.apiKey()) }
    val article by homeScreenViewModel.article.collectAsState()
    val username by homeScreenViewModel.username.collectAsState()
    var motivationalQuote by remember { mutableStateOf("" to "") }

    var showUsernameEntryBox by remember { mutableStateOf(false) }
    var showMotivationalQuoteBox by remember { mutableStateOf(false) }
    var readArticleBoxExpanded by remember { mutableStateOf(false) }
    val restoreKeyInformationSeen by homeScreenViewModel.restoreKeyInformationSeen.collectAsState()

    val listOfGreetings = listOf(
        "Hey there,\n$username.",
        "It's great to have you back!",
        "Welcome back,\n$username!",
        "Hello, $username!",
        "Hi there!",
        "Good to see you again!",
        "Glad you're here!",
        "Ready to get started?",
        "Let's get started!",
        "Let's make today count.",
        "Time to get things done.",
        "Hope you're having a great day!",
        "Everything is ready for you.",
        "Great to see you, $username!",
        "Let's do this!",
        "You've got this!",
        "One step at a time.",
        "Every day is a fresh start.",
        "Ready when you are.",
        "Let's keep the momentum going!",
        "Welcome back.\nLet's continue.",
        "Nice to see you again, $username!",
        "Hope you're doing well, $username!",
        "Let's achieve something great today.",
        "Your next step starts here.",
        "Another day,\nanother opportunity.",
        "Success starts with a single step.",
        "Let's make some progress!",
        "Happy to see you back, $username!"
    )

    var greetingText by rememberSaveable { mutableStateOf(if (username.isBlank()) "Welcome, Stranger!" else listOfGreetings.random()) }

    LaunchedEffect(username) {
        if (username.isNotBlank() && greetingText.contains("Stranger"))
            greetingText = "Welcome,\n$username!"
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult (
        contract = ActivityResultContracts.RequestPermission()
    ) {}

    LaunchedEffect(Unit) {
        homeScreenViewModel.getDailyArticle()
        motivationalQuote = homeScreenViewModel.motivationalQuote()

        if (username.isBlank()) {
            delay(1000)
            showUsernameEntryBox = true
        } else if (showMotivationalQuote) {
            showMotivationalQuoteBox = true
        }
    }

    LaunchedEffect(showMotivationalQuote) {
        showMotivationalQuoteBox = showMotivationalQuote
    }

    Column(
        modifier = modifier
            .verticalScroll(verticalScroll)
            .background(
                color = Color.White
            )
            .fillMaxHeight()
            .padding(horizontal = 16.dp),
        horizontalAlignment = Alignment.Start,
        verticalArrangement = Arrangement.Top
    ) {
        Spacer(
            modifier = Modifier
                .height(32.dp)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(80.dp)
                .padding(vertical = 16.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.Center
        ) {
            Column(
                modifier = Modifier.weight(3f)
            ) {
                HomeGreeting(text = greetingText)

                Spacer(
                    modifier = Modifier
                        .weight(1f)
                )

                Text(
                    text = "What decision are you working on today?",
                    fontSize = typography.titleMedium.fontSize * 0.75f,
                    fontWeight = FontWeight.Light,
                    color = Color.Black
                )
            }

            Spacer(
                modifier = Modifier
                    .width(16.dp)
            )

            Box(
                modifier = Modifier
                    .padding(top = 16.dp)
                    .shadow(
                        elevation = 8.dp,
                        shape = RoundedCornerShape(12.dp)
                    )
                    .background(
                        DecisionBlueLight,
                        RoundedCornerShape(12.dp)
                    )
                    .border(
                        1.dp,
                        Color.Transparent,
                        RoundedCornerShape(12.dp)
                    )
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(DecisionBlueLight)
                    .clickable(){
                        onSettingsHistoryClicked()
                    },
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(R.drawable.settings_foreground),
                    contentDescription = null,
                    modifier = Modifier
                        .size(26.dp)
                )
            }
        }

        NewDecisionButton(onClicked = onClicked)

        Spacer(
            modifier = Modifier
                .height(8.dp)
        )

        if (overview.recentDecisions.isNotEmpty()) {
            RecentDecisionsSection(
                decisions = overview.recentDecisions,
                onViewAllClicked = onViewHistoryRequested,
                onShowOldDecisionClicked = onShowOldDecisionClicked
            )
        }

        Spacer(
            modifier = Modifier
                .height(8.dp)
        )

        LearnMoreAboutSection(
            title = article.title.ifBlank { "Loading A New Topic" },
            shortText = article.summary,
            onReadArticleClicked = {
                readArticleBoxExpanded = true
            }
        )

        Spacer(
            modifier = Modifier
                .height(8.dp)
        )

        YourDecisionJourneySection(
            averageConfidence = overview.averageConfidence,
            amountOfDecisions = overview.amountOfDecisions,
            averageOptionsPerDecision = overview.averageOptionsPerDecision
        )

        Spacer(
            modifier = Modifier
                .height(8.dp)
        )
    }

    if (showUsernameEntryBox && restoreKeyInformationSeen) {
        EnterUsernameDialog(
            onDismissRequest = {
                showUsernameEntryBox = false
            },
            onAdd = { newUsername ->
                showUsernameEntryBox = false
                homeScreenViewModel.setUsername(newUsername)

                if (Build.VERSION.SDK_INT >= 33) {
                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            }
        )

        return
    }

    if (readArticleBoxExpanded) {
        ReadArticleDialog(
            title = article.title,
            text = article.content,
            modifier = modifier,
            onCloseArticleClicked = {
                readArticleBoxExpanded = false
            }
        )

        return
    }

    if (showMotivationalQuoteBox) {
        MotivationalQuoteDialog(
            quote = motivationalQuote.first,
            person = motivationalQuote.second,
            onDismissRequest = {
                showMotivationalQuoteBox = false
            }
        )

        return
    }

    if (!restoreKeyInformationSeen) {
        RestoreKeyDialog(
            restoreKey = restoreKey,
            onDismissRequest = {
                homeScreenViewModel.setRestoreKeyInformationSeen()
            }
        )

        return
    }
}

@Composable
private fun HomeGreeting(text: String) {
    val typography = LocalAppTypography.current
    var layout by remember(text) { mutableStateOf<TextLayoutResult?>(null) }
    val lineCount = layout?.lineCount ?: 0
    val lineProgress = remember(text) { Animatable(0f) }
    var revealStarted by remember(text) { mutableStateOf(false) }

    LaunchedEffect(text, lineCount) {
        if (lineCount == 0) return@LaunchedEffect

        val durationScale = coroutineContext[MotionDurationScale]?.scaleFactor ?: 1f
        revealStarted = false
        lineProgress.snapTo(0f)
        delay(HOME_GREETING_DELAY_MS)
        revealStarted = true
        for (line in 1..lineCount) {
            lineProgress.animateTo(line.toFloat(), tween(HOME_GREETING_LINE_ENTER_MS))
            if (line < lineCount) {
                delay((HOME_GREETING_LINE_GAP_MS * durationScale).toLong())
            }
        }
    }

    Text(
        text = text,
        fontSize = typography.titleLarge.fontSize,
        fontWeight = FontWeight.SemiBold,
        color = Color.Black,
        textAlign = TextAlign.Start,
        maxLines = 3,
        lineHeight = 34.sp,
        onTextLayout = { layout = it },
        modifier = Modifier
            .then(if (revealStarted) Modifier else Modifier.clearAndSetSemantics {})
            .padding(bottom = 2.dp)
            .drawWithContent {
                val textLayout = layout ?: return@drawWithContent
                val progress = lineProgress.value
                if (progress >= textLayout.lineCount) {
                    drawContent()
                    return@drawWithContent
                }

                // Draw the measured lines in separate clips so wrapping and height stay fixed.
                for (line in 0 until textLayout.lineCount) {
                    val fraction = (progress - line).coerceIn(0f, 1f)
                    if (fraction == 0f) break
                    clipRect(top = textLayout.getLineTop(line), bottom = textLayout.getLineBottom(line)) {
                        translate(left = -size.width * (1f - fraction)) {
                            this@drawWithContent.drawContent()
                        }
                    }
                }
            }
    )
}
