package com.molokosoft.decisionengine.commonuielements.buttons

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.molokosoft.decisionengine.theme.DecisionBlue
import com.molokosoft.decisionengine.theme.LocalAppTypography

@Composable
fun ActionButtonWithSecondaryText(
    actionText: String,
    onAction: () -> Unit,
    secondaryText: String,
    onSecondaryAction: (() -> Unit)?,
    modifier: Modifier = Modifier,
    actionEnabled: Boolean = true,
    secondaryTextSpacing: Dp = 16.dp,
    secondaryTextDecoration: TextDecoration? = TextDecoration.Underline,
    showBorder: Boolean = true
) {
    val typography = LocalAppTypography.current
    val buttonShape = RoundedCornerShape(64.dp)

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .height(64.dp)
                .fillMaxWidth(0.75f)
                .then(
                    if (showBorder) Modifier.border(1.dp, DecisionBlue, buttonShape)
                    else Modifier
                )
                .background(DecisionBlue, buttonShape)
                .clickable(enabled = actionEnabled, onClick = onAction),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = actionText,
                textAlign = TextAlign.Center,
                color = Color.White
            )
        }

        Spacer(modifier = Modifier.height(secondaryTextSpacing))

        Text(
            text = secondaryText,
            textAlign = TextAlign.Center,
            color = Color.Black,
            fontSize = typography.titleSmall.fontSize,
            textDecoration = secondaryTextDecoration,
            modifier = onSecondaryAction?.let { Modifier.clickable(onClick = it) } ?: Modifier
        )
    }
}
