package com.draftcut.app.feature.workspace

enum class EditorMode {
    SCRIPT,
    STORYBOARD
}

enum class Mp3SyncStatus {
    NO_MP3,
    MP3_SYNCED,
    MP3_STALE
}

data class SampleSceneItem(
    val id: String,
    val title: String,
    val syncStatus: Mp3SyncStatus
)

data class WorkspaceUiState(
    val selectedSceneId: String? = "scene_01",
    val activeMode: EditorMode = EditorMode.SCRIPT,
    val scenes: List<SampleSceneItem> = defaultSampleScenes(),
    val noMp3PromptVisible: Boolean = false,
    val isGeneratingMp3: Boolean = false
)

sealed interface WorkspaceEvent {
    data class SelectScene(val sceneId: String) : WorkspaceEvent
    data class SwitchMode(val targetMode: EditorMode) : WorkspaceEvent
    data object ConfirmGenerateAndOpenStoryboard : WorkspaceEvent
    data object DismissNoMp3Prompt : WorkspaceEvent
}

fun defaultSampleScenes(): List<SampleSceneItem> = listOf(
    SampleSceneItem("scene_01", "01_hook.txt", Mp3SyncStatus.MP3_SYNCED),
    SampleSceneItem("scene_02", "02_concept.txt", Mp3SyncStatus.NO_MP3),
    SampleSceneItem("scene_03", "03_example.txt", Mp3SyncStatus.MP3_STALE)
)
