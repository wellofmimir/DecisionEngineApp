package com.molokosoft.decisionengine.paywall.one.dialogs

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.molokosoft.decisionengine.R
import com.molokosoft.decisionengine.theme.DecisionBlue
import com.molokosoft.decisionengine.theme.DecisionBlueLight
import com.molokosoft.decisionengine.theme.LocalAppTypography

@Composable
fun HiddenBiasesDialog(onDismissRequest: () -> Unit) {
    FeatureBenefitDialog(
        imageResource = R.drawable.diagnosis_foreground,
        title = "Hidden Biases",
        subtitle = "Notice what may be shaping your point of view.",
        sections = listOf(
            "Look beyond first impressions" to
                    "Familiarity, assumptions, and outside pressure can influence a choice before you have compared the options. A structured analysis helps bring those influences into view.",
            "Make space for a more deliberate choice" to
                    "By weighing each option against the priorities you identified, you can pause, question your assumptions, and decide with greater awareness."
        ),
        closingMessage = "These insights are prompts for reflection, not judgments about you. The final decision always remains yours.",
        onDismissRequest = onDismissRequest
    )
}

@Composable
fun HiddenFactorsDialog(onDismissRequest: () -> Unit) {
    FeatureBenefitDialog(
        imageResource = R.drawable.eye_foreground,
        title = "Hidden Factors",
        subtitle = "Lorem ipsum dolor sit amet.",
        sections = listOf(
            "Lorem ipsum" to
                    "Lorem ipsum dolor sit amet, consectetur adipiscing elit. Integer vitae justo sed neque interdum ultrices.",
            "Lorem ipsum" to
                    "Donec at sapien vel erat suscipit consequat. Sed euismod, magna non gravida aliquet, neque sem tincidunt arcu, vitae posuere erat justo a nibh."
        ),
        closingMessage = "Lorem ipsum dolor sit amet, consectetur adipiscing elit.",
        onDismissRequest = onDismissRequest
    )
}

@Composable
fun YourResultsDialog(onDismissRequest: () -> Unit) {
    FeatureBenefitDialog(
        imageResource = R.drawable.analysis_foreground,
        title = "Your Results",
        subtitle = "Lorem ipsum dolor sit amet.",
        sections = listOf(
            "Lorem ipsum" to
                    "Lorem ipsum dolor sit amet, consectetur adipiscing elit. Curabitur quis nibh sed erat feugiat bibendum.",
            "Lorem ipsum" to
                    "Vestibulum ante ipsum primis in faucibus orci luctus et ultrices posuere cubilia curae; aliquam erat volutpat."
        ),
        closingMessage = "Lorem ipsum dolor sit amet, consectetur adipiscing elit.",
        onDismissRequest = onDismissRequest
    )
}

@Composable
fun YourNextStepsDialog(onDismissRequest: () -> Unit) {
    FeatureBenefitDialog(
        imageResource = R.drawable.upwards_trend_file_foreground,
        title = "Your Next Steps",
        subtitle = "Turn your decision into a clear way forward.",
        sections = listOf(
            "Start with a practical first step" to
                    "Your results can help turn a recommendation into manageable actions, so you know where to begin instead of feeling stuck between options.",
            "Move forward with the trade-offs in view" to
                    "Keep possible challenges and blind spots in mind as you act. You can use the roadmap to revisit your priorities and adjust your plan when circumstances change."
        ),
        closingMessage = "DecisionEngine helps you think through the next move. You stay in control of what you choose to do.",
        onDismissRequest = onDismissRequest
    )
}

@Composable
private fun FeatureBenefitDialog(
    imageResource: Int,
    title: String,
    subtitle: String,
    sections: List<Pair<String, String>>,
    closingMessage: String,
    onDismissRequest: () -> Unit
) {
    val typography = LocalAppTypography.current

    Dialog(onDismissRequest = onDismissRequest) {
        Column(
            modifier = Modifier
                .heightIn(max = 640.dp)
                .verticalScroll(rememberScrollState())
                .fillMaxWidth()
                .background(Color.White, RoundedCornerShape(16.dp))
                .padding(vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Top
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(DecisionBlueLight),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = imageResource),
                    contentDescription = null,
                    modifier = Modifier.size(44.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = title,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                textAlign = TextAlign.Center,
                fontSize = typography.titleMedium.fontSize,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = subtitle,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                textAlign = TextAlign.Center,
                fontSize = typography.titleSmall.fontSize,
                fontWeight = FontWeight.SemiBold,
                color = DecisionBlue
            )

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(
                modifier = Modifier.fillMaxWidth(0.85f),
                color = DecisionBlueLight
            )
            Spacer(modifier = Modifier.height(16.dp))

            sections.forEach { (sectionTitle, text) ->
                Text(
                    text = sectionTitle,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    textAlign = TextAlign.Start,
                    fontSize = typography.titleSmall.fontSize,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.Black
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = text,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    textAlign = TextAlign.Start,
                    fontSize = typography.bodyLarge.fontSize,
                    color = Color.Black
                )

                Spacer(modifier = Modifier.height(14.dp))
            }

            Text(
                text = closingMessage,
                modifier = Modifier
                    .fillMaxWidth(0.9f)
                    .background(DecisionBlueLight, RoundedCornerShape(12.dp))
                    .padding(12.dp),
                textAlign = TextAlign.Center,
                fontSize = typography.bodyMedium.fontSize,
                fontWeight = FontWeight.Medium,
                color = Color.Black
            )

            Spacer(modifier = Modifier.height(16.dp))

            Box(
                modifier = Modifier
                    .height(56.dp)
                    .fillMaxWidth(0.75f)
                    .border(1.dp, DecisionBlue, RoundedCornerShape(56.dp))
                    .background(DecisionBlue, RoundedCornerShape(56.dp))
                    .clickable(onClick = onDismissRequest),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Got It",
                    textAlign = TextAlign.Center,
                    fontSize = typography.bodyLarge.fontSize,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}
