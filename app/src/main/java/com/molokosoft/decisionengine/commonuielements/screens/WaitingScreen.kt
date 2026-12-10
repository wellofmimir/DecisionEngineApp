package com.molokosoft.decisionengine.commonuielements.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

import com.molokosoft.decisionengine.commonuielements.DecisionEngineLogo
import com.molokosoft.decisionengine.theme.LocalAppTypography
import kotlinx.coroutines.delay

@Composable
fun WaitingScreen(
    modifier: Modifier = Modifier,
    texts: List<String>
){
    val typography =
        LocalAppTypography.current

    var text by remember { mutableStateOf(texts.random()) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(3000)
            text = texts.filter {
                it != text
            }.random()
        }
    }

    Column(
        modifier = modifier
            .background(
                color = Color.White
            )
            .fillMaxWidth(),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        DecisionEngineLogo()

        Text(
            text = text,
            fontSize = typography.titleMedium.fontSize,
            fontWeight = FontWeight.Normal,
            color = Color.Black,
            textAlign = TextAlign.Center,
            lineHeight = 40.sp
        )

        Spacer(
            modifier = Modifier
                .weight(1f)
        )
    }
}
