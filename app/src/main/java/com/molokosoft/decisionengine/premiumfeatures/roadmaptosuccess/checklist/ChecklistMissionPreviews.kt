package com.molokosoft.decisionengine.premiumfeatures.roadmaptosuccess.checklist

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.molokosoft.decisionengine.premiumfeatures.roadmaptosuccess.checklist.model.ChecklistMissionUiState
import com.molokosoft.decisionengine.premiumfeatures.roadmaptosuccess.checklist.model.ChecklistTaskStatus
import com.molokosoft.decisionengine.premiumfeatures.roadmaptosuccess.checklist.data.universityAdmissionChecklistMission
import com.molokosoft.decisionengine.theme.DecisionEngineTheme

@Preview(name = "Undiscovered", showBackground = true, device = "spec:width=411dp,height=891dp")
@Composable
private fun ChecklistMissionUndiscoveredPreview() {
    ChecklistMissionPreview(state = ChecklistMissionUiState(missionId = universityAdmissionChecklistMission.id))
}

@Preview(name = "Partially completed", showBackground = true, device = "spec:width=411dp,height=891dp")
@Composable
private fun ChecklistMissionPartialPreview() {
    ChecklistMissionPreview(
        state = ChecklistMissionUiState(
            missionId = universityAdmissionChecklistMission.id,
            isChecklistRevealed = true,
            taskStatuses = mapOf(
                "verify_admission_requirements" to ChecklistTaskStatus.COMPLETED,
                "prepare_documents" to ChecklistTaskStatus.COMPLETED
            )
        )
    )
}

@Preview(name = "Completed", showBackground = true, device = "spec:width=411dp,height=891dp")
@Composable
private fun ChecklistMissionCompletedPreview() {
    ChecklistMissionPreview(
        state = ChecklistMissionUiState(
            missionId = universityAdmissionChecklistMission.id,
            isChecklistRevealed = true,
            taskStatuses = universityAdmissionChecklistMission.tasks.associate {
                it.id to ChecklistTaskStatus.COMPLETED
            },
            isMissionCompleted = true
        )
    )
}

@Preview(name = "Skipped task", showBackground = true, device = "spec:width=411dp,height=891dp")
@Composable
private fun ChecklistMissionSkippedPreview() {
    ChecklistMissionPreview(
        state = ChecklistMissionUiState(
            missionId = universityAdmissionChecklistMission.id,
            isChecklistRevealed = true,
            taskStatuses = mapOf(
                "verify_admission_requirements" to ChecklistTaskStatus.COMPLETED,
                "confirm_deadlines" to ChecklistTaskStatus.NOT_APPLICABLE
            )
        )
    )
}

@Composable
private fun ChecklistMissionPreview(state: ChecklistMissionUiState) {
    DecisionEngineTheme(dynamicColor = false) {
        ChecklistMissionScreen(
            mission = universityAdmissionChecklistMission,
            state = state,
            onRevealChecklist = {},
            onTaskStatusChanged = { _, _ -> },
            onCompleteMission = {}
        )
    }
}
