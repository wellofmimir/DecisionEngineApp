package com.molokosoft.decisionengine.decisionresultscreen.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.molokosoft.decisionengine.network.backend.model.dto.decision.DecisionAnalysisResult
import com.molokosoft.decisionengine.repositories.model.OptionAnalysis
import com.molokosoft.decisionengine.theme.DecisionBlueLight
import com.molokosoft.decisionengine.theme.LocalAppTypography
import com.molokosoft.decisionengine.theme.DecisionBlue

@Composable
fun OptionComparisonScreen(
    modifier: Modifier = Modifier,
    decisionAnalysisResult: DecisionAnalysisResult?,
    optionAnalyses: List<OptionAnalysis>,
    onContinueButtonText: String,
    onContinueClicked: () -> Unit
) {
    val typography = LocalAppTypography.current
    val pagerState = rememberPagerState(pageCount = { optionAnalyses.size })
    val cardScrollStates = remember(optionAnalyses) {
        optionAnalyses.map { ScrollState(0) }
    }
    val currentCardScrollState = cardScrollStates.getOrNull(pagerState.currentPage)
    val isAtCardBottom by remember(currentCardScrollState) {
        derivedStateOf {
            currentCardScrollState == null ||
                (currentCardScrollState.viewportSize > 0 &&
                    (currentCardScrollState.maxValue == 0 ||
                        currentCardScrollState.value >= currentCardScrollState.maxValue))
        }
    }
    val isLastPagerCard = pagerState.currentPage == optionAnalyses.lastIndex
    var finishAreaShown by remember(pagerState.currentPage) { mutableStateOf(false) }

    LaunchedEffect(isLastPagerCard, isAtCardBottom) {
        if (isLastPagerCard && isAtCardBottom) {
            finishAreaShown = true
        }
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        if (optionAnalyses.isNotEmpty()) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) { page ->
                val cardShape = RoundedCornerShape(24.dp)

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                        .shadow(8.dp, cardShape)
                        .background(DecisionBlueLight, cardShape)
                        .border(1.dp, DecisionBlue.copy(alpha = 0.3f), cardShape)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(cardScrollStates[page])
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Score Breakdown",
                            textAlign = TextAlign.Center,
                            fontSize = typography.titleLarge.fontSize,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.Black,
                            lineHeight = 32.sp
                        )

                        Text(
                            text = "See how each option performs across your criteria.",
                            textAlign = TextAlign.Center,
                            fontSize = typography.titleSmall.fontSize,
                            color = Color.Black,
                            lineHeight = 16.sp
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        OptionAnalysisCard(
                            optionAnalysis = optionAnalyses[page],
                            showSurface = false,
                            showLogo = false
                        )
                    }
                }
            }

            PagerIndicator(
                pageCount = optionAnalyses.size,
                currentPage = pagerState.currentPage,
                modifier = Modifier.padding(4.dp)
            )
        } else {
            Spacer(modifier = Modifier.weight(1f))
        }

        if (isLastPagerCard) {
            this@Column.AnimatedVisibility(
                visible = finishAreaShown,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(64.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .height(64.dp)
                                .fillMaxWidth(0.75f)
                                .border(1.dp, DecisionBlue, RoundedCornerShape(64.dp))
                                .background(DecisionBlue, RoundedCornerShape(64.dp))
                                .clickable(onClick = onContinueClicked),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = onContinueButtonText,
                                textAlign = TextAlign.Center,
                                color = Color.White
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}
