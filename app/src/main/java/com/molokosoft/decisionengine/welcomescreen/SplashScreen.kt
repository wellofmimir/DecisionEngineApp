package com.molokosoft.decisionengine.welcomescreen

import android.window.SplashScreen
import com.molokosoft.decisionengine.commonuielements.DecisionEngineLogo
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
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
import com.molokosoft.decisionengine.theme.LocalAppTypography
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    modifier: Modifier = Modifier,
    onDone: () -> Unit
) {
    LaunchedEffect(Unit) {
        delay(1250)
        onDone()
    }

    val typography = LocalAppTypography.current

    Column(
        modifier = modifier
            .background(
                color = Color.White
            )
            .fillMaxWidth(),
        verticalArrangement = Arrangement.Top,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        DecisionEngineLogo(compassLike = false)

        Text(
            text = buildAnnotatedString {
                withStyle(
                    style = SpanStyle(
                        fontSize = typography.titleLarge.fontSize * 1.5f,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.Black
                    )
                ) {
                    append("Decision")
                }

                withStyle(
                    style = SpanStyle(
                        fontSize = typography.titleLarge.fontSize * 1.5f,
                        fontWeight = FontWeight.SemiBold,
                        color = DecisionBlue
                    )
                ) {
                    append("Engine")
                }
            },
            textAlign = TextAlign.Center,
            lineHeight = 40.sp
        )

        Spacer(
            modifier = Modifier
                .height(16.dp)
        )

        Spacer(
            modifier = Modifier
                .height(16.dp)
        )

        Spacer(
            modifier = Modifier
                .weight(1f)
        )

        Spacer(
            modifier = Modifier
                .height(16.dp)
        )

        Text( //leerer Text, damit der Abstand des Buttons gleich ist wie bei anderen Screens
            text = "",
            textAlign = TextAlign.Center,
            color = Color.Black,
            fontSize = typography.titleSmall.fontSize,
            textDecoration = TextDecoration.Underline,
        )

        Spacer(
            modifier = Modifier
                .height(16.dp)
        )
    }
}
