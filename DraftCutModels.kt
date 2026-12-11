package com.draftcut.app.core.model

enum class EditorMode {
    SCRIPT,
    STORYBOARD
}

enum class Mp3SyncStatus {
    NO_MP3,
    MP3_SYNCED,
    MP3_STALE
}

enum class DraftSaveState {
    SAVED,
    UNSAVED_DRAFT
}

enum class PlaybackScope {
    NONE,
    ALL_PROJECT,
    FOLDER,
    SINGLE_FILE
}

enum class AspectRatioPreset {
    LANDSCAPE_16_9,
    PORTRAIT_9_16
}

data class WorkspaceProject(
    val rootUriString: String,
    val displayName: String,
    val totalDurationMs: Long = 0L,
    val suggestedNextSceneFileName: String = "01_scene.txt",
    val lastScannedAtEpochMs: Long = 0L
)

sealed interface TreeNode {
    val id: String
    val parentFolderId: String?
    val sortOrder: Int

    data class FolderNode(
        override val id: String,
        override val parentFolderId: String?,
        val name: String,
        val relativePath: String,
        override val sortOrder: Int,
        val isExpanded: Boolean = true,
        val children: List<TreeNode> = emptyList(),
        val totalChildMp3DurationMs: Long = 0L
    ) : TreeNode

    data class SceneNode(
        override val id: String,
        override val parentFolderId: String?,
        val txtFileName: String,
        val mp3FileName: String? = null,
        val txtUriString: String,
        val mp3UriString: String? = null,
        override val sortOrder: Int,
        val syncStatus: Mp3SyncStatus = Mp3SyncStatus.NO_MP3,
        val hasUnsavedChanges: Boolean = false,
        val audioDurationMs: Long? = null,
        val cueCount: Int = 0,
        val hasOutOfBoundsCues: Boolean = false
    ) : TreeNode
}

data class PlaybackQueueState(
    val scope: PlaybackScope = PlaybackScope.NONE,
    val activeScopeId: String? = null,
    val queueSceneIds: List<String> = emptyList(),
    val currentIndex: Int = -1,
    val activePlayingSceneId: String? = null,
    val isPlaying: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val skippedNoMp3Count: Int = 0
)

data class ScriptEditorState(
    val sceneId: String,
    val fileName: String,
    val persistedText: String = "",
    val draftText: String = "",
    val saveState: DraftSaveState = DraftSaveState.SAVED,
    val syncStatus: Mp3SyncStatus = Mp3SyncStatus.NO_MP3,
    val wordCount: Int = 0,
    val charCount: Int = 0,
    val estimatedDurationMs: Long = 0L,
    val actualMp3DurationMs: Long? = null,
    val isGeneratingMp3: Boolean = false,
    val lastErrorMessage: String? = null
)

data class ImageCuePin(
    val id: String,
    val sceneId: String,
    val imageUriString: String,
    val imageFileName: String,
    val startTimeMs: Long,
    val endTimeMs: Long,
    val isOutOfBounds: Boolean = false,
    val noteOrPrompt: String = ""
)

data class StoryboardState(
    val sceneId: String,
    val mp3DurationMs: Long = 0L,
    val playheadMs: Long = 0L,
    val isScrubbing: Boolean = false,
    val aspectRatio: AspectRatioPreset = AspectRatioPreset.LANDSCAPE_16_9,
    val waveformPeaks: List<Float> = emptyList(),
    val silenceValleyMs: List<Long> = emptyList(),
    val cues: List<ImageCuePin> = emptyList(),
    val selectedCueId: String? = null,
    val isAuditioningCut: Boolean = false,
    val isExportingRoughMp4: Boolean = false,
    val lastExportSummary: String? = null
)

data class NoMp3PromptState(
    val isVisible: Boolean = false,
    val targetSceneId: String? = null,
    val targetFileName: String? = null,
    val isScriptEmpty: Boolean = false,
    val isGeneratingAndOpening: Boolean = false
)

data class DraftCutState(
    val project: WorkspaceProject? = null,
    val treeNodes: List<TreeNode> = emptyList(),
    val selectedSceneId: String? = null,
    val activeMode: EditorMode = EditorMode.SCRIPT,
    val playback: PlaybackQueueState = PlaybackQueueState(),
    val scriptEditor: ScriptEditorState? = null,
    val storyboard: StoryboardState? = null,
    val noMp3Prompt: NoMp3PromptState = NoMp3PromptState(),
    val bannerMessage: String? = null
)
