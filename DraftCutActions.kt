package com.draftcut.app.core.state

import com.draftcut.app.core.model.TreeNode
import com.draftcut.app.core.model.WorkspaceProject

/**
 * Root action vocabulary for DraftCut.
 * Append new feature groups in order (A1 -> A2 -> ... -> C2) using the section markers below.
 */
sealed interface DraftCutAction {

    // --- A1: Topic Folder & Smart New Scene ---
    data object PickWorkspaceFolder : DraftCutAction

    data class WorkspaceFolderLoaded(
        val project: WorkspaceProject,
        val treeNodes: List<TreeNode>,
        val initialSelectedSceneId: String? = null
    ) : DraftCutAction

    data class CreateNewScene(
        val parentFolderId: String? = null,
        val fileName: String,
        val initialText: String = ""
    ) : DraftCutAction

    data object BatchGenerateMissingOrStaleMp3 : DraftCutAction

    // --- A2: Nested Folder & Scene Tree (append next) ---
    // --- A3: MP3 Sync State Badges (append next) ---
    // --- A4: Hierarchical Play Controls (append next) ---
    // --- B1: RHS Header, Mode Switch & NO_MP3 Gate (append next) ---
    // --- B2 & B3: Script Metrics & Multi-Line Editor (append next) ---
    // --- B4: Gen MP3 / Update MP3 (append next) ---
    // --- C1: Preview Canvas & + Add Img (append next) ---
    // --- D1: Waveform Scrubber & Playhead (append next) ---
    // --- D2: Snapshot Cue Pins, Silence Snap & Segments (append next) ---
    // --- C2: Cut Audition & Rough MP4 Export (append next) ---
}
