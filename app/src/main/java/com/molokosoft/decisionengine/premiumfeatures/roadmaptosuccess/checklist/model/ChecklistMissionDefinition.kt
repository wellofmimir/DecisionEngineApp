package com.molokosoft.decisionengine.premiumfeatures.roadmaptosuccess.checklist.model

import androidx.annotation.DrawableRes

data class ChecklistMissionDefinition(
    val id: String,
    val missionNumber: Int,
    val title: String,
    val description: String,
    val whyItMatters: String,
    @DrawableRes val iconResource: Int,
    val tasks: List<ChecklistTaskDefinition>
)

data class ChecklistTaskDefinition(
    val id: String,
    val title: String,
    val description: String? = null
)

enum class ChecklistTaskStatus {
    PENDING,
    COMPLETED,
    NOT_APPLICABLE
}

data class ChecklistMissionUiState(
    val missionId: String? = null,
    val isChecklistRevealed: Boolean = false,
    val taskStatuses: Map<String, ChecklistTaskStatus> = emptyMap(),
    val isMissionCompleted: Boolean = false
)

data class ChecklistProgress(
    val completedCount: Int,
    val applicableCount: Int
) {
    val percentage: Int
        get() = if (applicableCount == 0) 0 else completedCount * 100 / applicableCount

    val progress: Float
        get() = if (applicableCount == 0) 0f else completedCount.toFloat() / applicableCount
}

fun ChecklistMissionDefinition.progressFor(state: ChecklistMissionUiState): ChecklistProgress {
    val applicableTasks = tasks.filter {
        state.taskStatuses[it.id] != ChecklistTaskStatus.NOT_APPLICABLE
    }

    return ChecklistProgress(
        completedCount = applicableTasks.count {
            state.taskStatuses[it.id] == ChecklistTaskStatus.COMPLETED
        },
        applicableCount = applicableTasks.size
    )
}

fun ChecklistMissionDefinition.canBeCompleted(state: ChecklistMissionUiState): Boolean {
    val progress = progressFor(state)
    return progress.applicableCount > 0 && progress.completedCount == progress.applicableCount
}
