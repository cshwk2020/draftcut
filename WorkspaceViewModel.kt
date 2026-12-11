package com.draftcut.app.feature.workspace

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class WorkspaceViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(WorkspaceUiState())
    val uiState: StateFlow<WorkspaceUiState> = _uiState.asStateFlow()

    fun onEvent(event: WorkspaceEvent) {
        when (event) {
            is WorkspaceEvent.SelectScene -> {
                _uiState.update { state ->
                    val target = state.scenes.firstOrNull { it.id == event.sceneId } ?: return@update state
                    val needsPrompt = state.activeMode == EditorMode.STORYBOARD &&
                        target.syncStatus == Mp3SyncStatus.NO_MP3
                    state.copy(
                        selectedSceneId = target.id,
                        noMp3PromptVisible = needsPrompt
                    )
                }
            }

            is WorkspaceEvent.SwitchMode -> {
                _uiState.update { state ->
                    if (event.targetMode == EditorMode.SCRIPT) {
                        state.copy(
                            activeMode = EditorMode.SCRIPT,
                            noMp3PromptVisible = false
                        )
                    } else {
                        val currentScene = state.scenes.firstOrNull { it.id == state.selectedSceneId }
                        if (currentScene?.syncStatus == Mp3SyncStatus.NO_MP3) {
                            state.copy(noMp3PromptVisible = true)
                        } else {
                            state.copy(
                                activeMode = EditorMode.STORYBOARD,
                                noMp3PromptVisible = false
                            )
                        }
                    }
                }
            }

            WorkspaceEvent.ConfirmGenerateAndOpenStoryboard -> {
                _uiState.update { state ->
                    val targetId = state.selectedSceneId ?: return@update state
                    val updatedScenes = state.scenes.map { scene ->
                        if (scene.id == targetId) scene.copy(syncStatus = Mp3SyncStatus.MP3_SYNCED)
                        else scene
                    }
                    state.copy(
                        scenes = updatedScenes,
                        activeMode = EditorMode.STORYBOARD,
                        noMp3PromptVisible = false,
                        isGeneratingMp3 = false
                    )
                }
            }

            WorkspaceEvent.DismissNoMp3Prompt -> {
                _uiState.update { state ->
                    state.copy(
                        activeMode = EditorMode.SCRIPT,
                        noMp3PromptVisible = false,
                        isGeneratingMp3 = false
                    )
                }
            }
        }
    }
}
