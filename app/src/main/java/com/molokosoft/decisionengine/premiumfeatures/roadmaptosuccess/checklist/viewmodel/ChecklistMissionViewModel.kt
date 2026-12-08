package com.molokosoft.decisionengine.premiumfeatures.roadmaptosuccess.checklist.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import com.molokosoft.decisionengine.premiumfeatures.roadmaptosuccess.checklist.model.ChecklistMissionDefinition
import com.molokosoft.decisionengine.premiumfeatures.roadmaptosuccess.checklist.model.ChecklistMissionUiState
import com.molokosoft.decisionengine.premiumfeatures.roadmaptosuccess.checklist.model.ChecklistTaskStatus
import com.molokosoft.decisionengine.premiumfeatures.roadmaptosuccess.checklist.model.canBeCompleted
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class ChecklistMissionViewModel(
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {
    private val _uiState = MutableStateFlow(ChecklistMissionUiState())
    val uiState = _uiState.asStateFlow()

    private var activeMission: ChecklistMissionDefinition? = null

    fun bindMission(mission: ChecklistMissionDefinition) {
        if (activeMission == mission && _uiState.value.missionId == mission.id) return

        activeMission = mission
        val prefix = missionPrefix(mission.id)
        val statuses = mission.tasks.associate { task ->
            val savedStatus = savedStateHandle.get<String>("$prefix.task.${task.id}")
            task.id to runCatching {
                if (savedStatus == null) ChecklistTaskStatus.PENDING
                else ChecklistTaskStatus.valueOf(savedStatus)
            }.getOrDefault(ChecklistTaskStatus.PENDING)
        }
        val restoredState = ChecklistMissionUiState(
            missionId = mission.id,
            isChecklistRevealed = savedStateHandle.get<Boolean>("$prefix.revealed") ?: false,
            taskStatuses = statuses,
            isMissionCompleted = savedStateHandle.get<Boolean>("$prefix.completed") ?: false
        ).let { state ->
            if (state.isMissionCompleted && !mission.canBeCompleted(state)) {
                state.copy(isMissionCompleted = false)
            } else {
                state
            }
        }

        _uiState.value = restoredState
        persist(mission, restoredState)
    }

    fun revealChecklist() {
        val mission = activeMission ?: return
        val updatedState = _uiState.value.copy(isChecklistRevealed = true)
        _uiState.value = updatedState
        persist(mission, updatedState)
    }

    fun updateTaskStatus(taskId: String, status: ChecklistTaskStatus) {
        val mission = activeMission ?: return
        if (mission.tasks.none { it.id == taskId }) return

        val currentState = _uiState.value
        if ((currentState.taskStatuses[taskId] ?: ChecklistTaskStatus.PENDING) == status) return

        val updatedState = currentState.copy(
            taskStatuses = currentState.taskStatuses + (taskId to status),
            isMissionCompleted = false
        )
        _uiState.value = updatedState
        persist(mission, updatedState)
    }

    fun completeMission(): Boolean {
        val mission = activeMission ?: return false
        val currentState = _uiState.value
        if (!mission.canBeCompleted(currentState)) return false

        val completedState = currentState.copy(isMissionCompleted = true)
        _uiState.value = completedState
        persist(mission, completedState)
        return true
    }

    private fun persist(
        mission: ChecklistMissionDefinition,
        state: ChecklistMissionUiState
    ) {
        val prefix = missionPrefix(mission.id)
        savedStateHandle["$prefix.revealed"] = state.isChecklistRevealed
        savedStateHandle["$prefix.completed"] = state.isMissionCompleted
        mission.tasks.forEach { task ->
            savedStateHandle["$prefix.task.${task.id}"] =
                (state.taskStatuses[task.id] ?: ChecklistTaskStatus.PENDING).name
        }
    }

    private fun missionPrefix(missionId: String) = "checklist-mission.$missionId"
}
