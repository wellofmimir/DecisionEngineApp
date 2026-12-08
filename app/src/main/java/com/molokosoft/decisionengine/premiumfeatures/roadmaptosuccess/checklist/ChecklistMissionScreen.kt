package com.molokosoft.decisionengine.premiumfeatures.roadmaptosuccess.checklist

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.molokosoft.decisionengine.commonuielements.buttons.ActionButtonWithSecondaryText
import com.molokosoft.decisionengine.premiumfeatures.roadmaptosuccess.checklist.model.ChecklistMissionDefinition
import com.molokosoft.decisionengine.premiumfeatures.roadmaptosuccess.checklist.model.ChecklistMissionUiState
import com.molokosoft.decisionengine.premiumfeatures.roadmaptosuccess.checklist.model.ChecklistTaskDefinition
import com.molokosoft.decisionengine.premiumfeatures.roadmaptosuccess.checklist.model.ChecklistTaskStatus
import com.molokosoft.decisionengine.premiumfeatures.roadmaptosuccess.checklist.model.canBeCompleted
import com.molokosoft.decisionengine.premiumfeatures.roadmaptosuccess.checklist.model.progressFor
import com.molokosoft.decisionengine.premiumfeatures.roadmaptosuccess.common.MissionProgressIndicator
import com.molokosoft.decisionengine.premiumfeatures.roadmaptosuccess.common.MissionSuccessScreen
import com.molokosoft.decisionengine.premiumfeatures.roadmaptosuccess.common.MissionWhyItMattersCard
import com.molokosoft.decisionengine.premiumfeatures.roadmaptosuccess.common.RoadmapMissionHeader
import com.molokosoft.decisionengine.premiumfeatures.roadmaptosuccess.checklist.viewmodel.ChecklistMissionViewModel
import com.molokosoft.decisionengine.theme.DecisionBlue
import com.molokosoft.decisionengine.theme.DecisionBlueLight
import com.molokosoft.decisionengine.theme.DecisionGreen
import com.molokosoft.decisionengine.theme.LocalAppTypography

@Composable
fun ChecklistMissionRoute(
    mission: ChecklistMissionDefinition,
    modifier: Modifier = Modifier,
    onContinueAfterCompletion: () -> Unit = {},
    missionViewModel: ChecklistMissionViewModel = viewModel()
) {
    val viewModelState by missionViewModel.uiState.collectAsStateWithLifecycle()
    var showSuccess by rememberSaveable(mission.id) { mutableStateOf(false) }

    LaunchedEffect(mission) {
        missionViewModel.bindMission(mission)
    }

    if (showSuccess) {
        MissionSuccessScreen(
            title = "Mission ${mission.missionNumber} complete!",
            text = "You completed all applicable steps. Great work!",
            onContinue = {
                showSuccess = false
                onContinueAfterCompletion()
            },
            modifier = modifier
        )
        return
    }

    val state = if (viewModelState.missionId == mission.id) {
        viewModelState
    } else {
        ChecklistMissionUiState()
    }

    ChecklistMissionScreen(
        mission = mission,
        state = state,
        onRevealChecklist = missionViewModel::revealChecklist,
        onTaskStatusChanged = missionViewModel::updateTaskStatus,
        onCompleteMission = {
            if (missionViewModel.completeMission()) {
                showSuccess = true
            }
        },
        onContinueAfterCompletion = onContinueAfterCompletion,
        modifier = modifier
    )
}

@Composable
fun ChecklistMissionScreen(
    mission: ChecklistMissionDefinition,
    state: ChecklistMissionUiState,
    onRevealChecklist: () -> Unit,
    onTaskStatusChanged: (taskId: String, status: ChecklistTaskStatus) -> Unit,
    onCompleteMission: () -> Unit,
    onContinueAfterCompletion: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val typography = LocalAppTypography.current
    val progress = mission.progressFor(state)
    val canComplete = mission.canBeCompleted(state)
    val missionIsComplete = state.isMissionCompleted && canComplete

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        RoadmapMissionHeader(
            missionNumber = mission.missionNumber,
            title = mission.title,
            description = mission.description,
            iconResource = mission.iconResource
        )

        Spacer(modifier = Modifier.height(16.dp))

        MissionWhyItMattersCard(
            missionId = mission.id,
            explanation = mission.whyItMatters
        )

        Spacer(modifier = Modifier.height(12.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(DecisionBlueLight)
                .padding(vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Your progress",
                fontSize = typography.titleMedium.fontSize,
                fontWeight = FontWeight.SemiBold,
                color = Color.Black
            )
            MissionProgressIndicator(
                completedCount = progress.completedCount,
                applicableCount = progress.applicableCount
            )
            Text(
                text = if (progress.applicableCount == 0) {
                    "No applicable tasks are currently included."
                } else {
                    "${progress.completedCount} of ${progress.applicableCount} applicable tasks completed"
                },
                modifier = Modifier.padding(horizontal = 16.dp),
                textAlign = TextAlign.Center,
                fontSize = typography.bodyLarge.fontSize,
                color = Color.Black
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (state.isChecklistRevealed) {
            Text(
                text = "Your checklist",
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                fontSize = typography.titleMedium.fontSize,
                fontWeight = FontWeight.SemiBold,
                color = Color.Black
            )

            mission.tasks.forEach { task ->
                ChecklistTaskCard(
                    task = task,
                    status = state.taskStatuses[task.id] ?: ChecklistTaskStatus.PENDING,
                    onStatusChanged = { status -> onTaskStatusChanged(task.id, status) }
                )
            }
        } else {
            RevealChecklistCard(
                taskCount = mission.tasks.size,
                onRevealChecklist = onRevealChecklist
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        MissionCompletionSection(
            missionIsComplete = missionIsComplete,
            canComplete = canComplete,
            applicableTaskCount = progress.applicableCount,
            onCompleteMission = onCompleteMission,
            onContinueAfterCompletion = onContinueAfterCompletion
        )

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun RevealChecklistCard(
    taskCount: Int,
    onRevealChecklist: () -> Unit
) {
    val typography = LocalAppTypography.current
    val hapticFeedback = LocalHapticFeedback.current
    val shape = RoundedCornerShape(20.dp)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(DecisionBlueLight, shape)
            .border(1.dp, DecisionBlue.copy(alpha = 0.35f), shape)
            .clickable {
                hapticFeedback.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onRevealChecklist()
            }
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(CircleShape)
                .background(DecisionBlue),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "↓",
                fontSize = 28.sp,
                color = Color.White
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "Tap to reveal",
            fontSize = typography.titleMedium.fontSize,
            fontWeight = FontWeight.SemiBold,
            color = DecisionBlue
        )
        Text(
            text = "$taskCount practical steps are ready when you are.",
            textAlign = TextAlign.Center,
            fontSize = typography.bodyLarge.fontSize,
            color = Color.Black
        )
    }
}

@Composable
private fun ChecklistTaskCard(
    task: ChecklistTaskDefinition,
    status: ChecklistTaskStatus,
    onStatusChanged: (ChecklistTaskStatus) -> Unit
) {
    val typography = LocalAppTypography.current
    val hapticFeedback = LocalHapticFeedback.current
    var isExpanded by rememberSaveable(task.id) { mutableStateOf(false) }
    val shape = RoundedCornerShape(16.dp)
    val isCompleted = status == ChecklistTaskStatus.COMPLETED
    val isNotApplicable = status == ChecklistTaskStatus.NOT_APPLICABLE
    val taskBackground by animateColorAsState(
        targetValue = when {
            isCompleted -> DecisionGreen.copy(alpha = 0.18f)
            isNotApplicable -> Color(0xFFF1F3F5)
            else -> Color.White
        },
        label = "task-card-background"
    )
    val checkboxColor by animateColorAsState(
        targetValue = when {
            isCompleted -> DecisionGreen
            isNotApplicable -> Color.LightGray
            else -> Color.White
        },
        label = "task-checkbox-color"
    )
    val borderColor = when {
        isCompleted -> DecisionGreen
        isNotApplicable -> Color.LightGray
        else -> DecisionBlue.copy(alpha = 0.4f)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp)
            .clip(shape)
            .background(taskBackground, shape)
            .border(1.dp, borderColor, shape)
            .padding(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(checkboxColor)
                    .border(1.5.dp, borderColor, CircleShape)
                    .clickable(
                        enabled = !isNotApplicable,
                        role = Role.Checkbox
                    ) {
                        hapticFeedback.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        onStatusChanged(
                            if (isCompleted) ChecklistTaskStatus.PENDING
                            else ChecklistTaskStatus.COMPLETED
                        )
                    }
                    .semantics {
                        stateDescription = when (status) {
                            ChecklistTaskStatus.PENDING -> "Not completed"
                            ChecklistTaskStatus.COMPLETED -> "Completed"
                            ChecklistTaskStatus.NOT_APPLICABLE -> "Not applicable"
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                this@Row.AnimatedVisibility(
                    visible = isCompleted,
                    enter = fadeIn() + scaleIn(),
                    exit = fadeOut() + scaleOut()
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.size(12.dp))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .clickable(
                        enabled = task.description != null && !isNotApplicable,
                        role = Role.Button
                    ) { isExpanded = !isExpanded }
            ) {
                Text(
                    text = task.title,
                    fontSize = typography.titleSmall.fontSize,
                    fontWeight = FontWeight.SemiBold,
                    color = if (isNotApplicable) Color.DarkGray else Color.Black,
                    textDecoration = if (isNotApplicable) TextDecoration.LineThrough else null
                )
                when {
                    isNotApplicable -> Text(
                        text = "Not applicable",
                        fontSize = typography.bodySmall.fontSize,
                        color = Color.DarkGray
                    )
                    task.description != null -> Text(
                        text = if (isExpanded) "Hide details" else "How to do this",
                        fontSize = typography.bodySmall.fontSize,
                        color = DecisionBlue
                    )
                }
            }
        }

        if (isExpanded && task.description != null && !isNotApplicable) {
            Text(
                text = task.description,
                modifier = Modifier.padding(start = 42.dp, top = 10.dp),
                fontSize = typography.bodyLarge.fontSize,
                color = Color.DarkGray
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp),
            horizontalArrangement = Arrangement.End
        ) {
            TextButton(
                onClick = {
                    hapticFeedback.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onStatusChanged(
                        if (isNotApplicable) ChecklistTaskStatus.PENDING
                        else ChecklistTaskStatus.NOT_APPLICABLE
                    )
                }
            ) {
                Text(
                    text = if (isNotApplicable) "Restore task" else "Not applicable",
                    color = DecisionBlue
                )
            }
        }
    }
}

@Composable
private fun MissionCompletionSection(
    missionIsComplete: Boolean,
    canComplete: Boolean,
    applicableTaskCount: Int,
    onCompleteMission: () -> Unit,
    onContinueAfterCompletion: () -> Unit
) {
    val typography = LocalAppTypography.current
    val hapticFeedback = LocalHapticFeedback.current
    val sectionColor = if (missionIsComplete) DecisionGreen.copy(alpha = 0.18f) else DecisionBlueLight
    val sectionShape = RoundedCornerShape(20.dp)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(sectionShape)
            .background(sectionColor, sectionShape)
            .border(
                1.dp,
                if (missionIsComplete) DecisionGreen else DecisionBlue.copy(alpha = 0.3f),
                sectionShape
            )
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = if (missionIsComplete) "Mission complete!" else "Ready to complete your mission?",
            textAlign = TextAlign.Center,
            fontSize = typography.titleMedium.fontSize,
            fontWeight = FontWeight.SemiBold,
            color = Color.Black
        )

        val supportingText = when {
            missionIsComplete -> "You completed all applicable steps. Great work!"
            applicableTaskCount == 0 -> "All tasks are marked not applicable. Restore a task before completing this mission."
            canComplete -> "All applicable tasks are complete. You can finish this mission now."
            else -> "Complete every applicable task to finish this mission."
        }
        if (missionIsComplete) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = supportingText,
                textAlign = TextAlign.Center,
                fontSize = typography.bodyLarge.fontSize,
                color = Color.Black
            )
            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = onContinueAfterCompletion,
                modifier = Modifier.fillMaxWidth(0.82f),
                colors = ButtonDefaults.buttonColors(
                    containerColor = DecisionBlue,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(64.dp)
            ) {
                Text("Continue")
            }
        } else {
            Spacer(modifier = Modifier.height(12.dp))
            ActionButtonWithSecondaryText(
                actionText = "Complete Mission",
                onAction = {
                    hapticFeedback.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onCompleteMission()
                },
                actionEnabled = canComplete,
                secondaryText = supportingText,
                onSecondaryAction = null,
                secondaryTextDecoration = null
            )
        }
    }
}
