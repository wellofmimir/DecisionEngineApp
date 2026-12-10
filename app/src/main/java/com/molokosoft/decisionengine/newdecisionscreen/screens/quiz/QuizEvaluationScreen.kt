package com.molokosoft.decisionengine.newdecisionscreen.screens.quiz

import com.molokosoft.decisionengine.commonuielements.DecisionEngineLogo
import com.molokosoft.decisionengine.commonuielements.buttons.ActionButtonWithSecondaryText
import com.molokosoft.decisionengine.commonuielements.dialogs.ErrorDialog

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.molokosoft.decisionengine.newdecisionscreen.dialogs.EnterCriterionDialog
import com.molokosoft.decisionengine.newdecisionscreen.viewmodel.model.QuizCriterion
import com.molokosoft.decisionengine.theme.DecisionBlue
import com.molokosoft.decisionengine.theme.DecisionBlueLight
import com.molokosoft.decisionengine.theme.LocalAppTypography

@Composable
fun QuizEvaluationScreen(
    criteria: List<QuizCriterion>,
    onCriterionAdded: (name: String, importance: Int) -> Unit,
    onImportanceChanged: (criterionId: String, importance: Int) -> Unit,
    onContinue: (List<QuizCriterion>) -> Unit,
    onBackClicked: () -> Unit,
    modifier: Modifier = Modifier
) {
    var removedCriterionIds by rememberSaveable { mutableStateOf(emptyList<String>()) }
    var showCriterionRequired by rememberSaveable { mutableStateOf(false) }
    var showAddCriterion by rememberSaveable { mutableStateOf(false) }
    val namedCriteria = criteria.filter { it.name.isNotBlank() }
    val editableCriteria = namedCriteria.filterNot { it.id in removedCriterionIds }
    val typography = LocalAppTypography.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
            .verticalScroll(rememberScrollState())
    ) {
        DecisionEngineLogo()

        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Your estimated decision\nprofile",
                modifier = Modifier.padding(horizontal = 16.dp),
                textAlign = TextAlign.Center,
                fontSize = typography.titleLarge.fontSize,
                fontWeight = FontWeight.SemiBold,
                color = Color.Black
            )

            Text(
                text = "The app estimated these priorities and importance levels from your quiz answers. Feel free to adjust them to better reflect what matters to you.",
                modifier = Modifier.padding(horizontal = 16.dp),
                textAlign = TextAlign.Center,
                fontSize = typography.titleSmall.fontSize,
                color = Color.Black
            )

            Spacer(modifier = Modifier.height(16.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .shadow(8.dp, RoundedCornerShape(12.dp))
                    .background(DecisionBlueLight, RoundedCornerShape(12.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                editableCriteria.forEachIndexed { index, criterion ->
                    Text(
                        text = criterion.name,
                        fontSize = typography.titleMedium.fontSize,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.Black,
                        textDecoration = TextDecoration.Underline
                    )

                    if (criterion.description.isNotBlank()) {
                        Text(
                            text = criterion.description,
                            fontSize = typography.titleSmall.fontSize,
                            color = Color.Black
                        )
                    }

                    val importance = criterion.initialWeight.coerceIn(1, 10)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        IconButton(
                            onClick = {
                                val updatedImportance = (importance - 1).coerceAtLeast(1)
                                onImportanceChanged(criterion.id, updatedImportance)
                            },
                            enabled = importance > 1
                        ) {
                            Icon(
                                imageVector = Icons.Default.Remove,
                                contentDescription = "Decrease importance",
                                tint = DecisionBlue
                            )
                        }
                        Text(
                            text = "Importance: $importance/10",
                            fontSize = typography.titleSmall.fontSize,
                            color = Color.Black
                        )
                        IconButton(
                            onClick = {
                                val updatedImportance = (importance + 1).coerceAtMost(10)
                                onImportanceChanged(criterion.id, updatedImportance)
                            },
                            enabled = importance < 10
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "Increase importance",
                                tint = DecisionBlue
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(5.dp))
                            .background(Color.White)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(importance / 10f)
                                .fillMaxHeight()
                                .background(DecisionBlue)
                        )
                    }

                    Text(
                        text = "Remove criterion",
                        modifier = Modifier
                            .align(Alignment.End)
                            .clickable {
                                val hasAnotherCriterion = namedCriteria.any {
                                    it.id != criterion.id && it.id !in removedCriterionIds
                                }
                                if (!hasAnotherCriterion) {
                                    showCriterionRequired = true
                                } else {
                                    removedCriterionIds = removedCriterionIds + criterion.id
                                }
                            },
                        fontSize = typography.titleSmall.fontSize,
                        color = DecisionBlue
                    )

                    if (index != editableCriteria.lastIndex) {
                        HorizontalDivider(color = Color.LightGray)
                    }
                }

                TextButton(
                    onClick = { showAddCriterion = true },
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                        tint = DecisionBlue
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Add criterion", color = DecisionBlue)
                }
            }

            Spacer(modifier = Modifier.weight(1f))
            ActionButtonWithSecondaryText(
                actionText = "Continue",
                onAction = {
                    val remainingCriteria = namedCriteria.filterNot { it.id in removedCriterionIds }
                    if (remainingCriteria.isEmpty()) {
                        showCriterionRequired = true
                    } else {
                        onContinue(remainingCriteria)
                    }
                },
                secondaryText = "Back to quiz",
                onSecondaryAction = onBackClicked,
                modifier = Modifier.padding(vertical = 16.dp)
            )
        }
    }

    if (showAddCriterion) {
        EnterCriterionDialog(
            existingCriterionNames = editableCriteria.map { it.name },
            onCriterionEntered = { name, importance ->
                showAddCriterion = false
                onCriterionAdded(name, importance)
            },
            onDismissRequest = { showAddCriterion = false }
        )
    }

    if (showCriterionRequired) {
        ErrorDialog(
            errorTitle = "Keep at least one criterion",
            errorMessage = "You need at least one criterion to rate your options.",
            onDismissRequest = { showCriterionRequired = false },
            onAcceptRequest = { showCriterionRequired = false }
        )
    }
}
