package com.draftcut.app.core.state

import com.draftcut.app.core.model.DraftCutState
import com.draftcut.app.core.model.DraftSaveState
import com.draftcut.app.core.model.Mp3SyncStatus
import com.draftcut.app.core.model.ScriptEditorState
import com.draftcut.app.core.model.TreeNode
import com.draftcut.app.core.model.WorkspaceProject

/**
 * Single pure state reducer for DraftCut.
 * Future feature slices append their `when` branches and pure helper functions below.
 */
fun reduceDraftCutState(
    state: DraftCutState,
    action: DraftCutAction
): DraftCutState = when (action) {
    // --- A1: Topic Folder & Smart New Scene ---
    is DraftCutAction.PickWorkspaceFolder,
    is DraftCutAction.WorkspaceFolderLoaded,
    is DraftCutAction.CreateNewScene,
    is DraftCutAction.BatchGenerateMissingOrStaleMp3 -> reduceA1FolderAndSceneCreation(state, action)

    // --- Append A2..C2 branches below ---
}

// ============================================================================
// A1: Topic Folder & Smart New Scene
// ============================================================================

private fun reduceA1FolderAndSceneCreation(
    state: DraftCutState,
    action: DraftCutAction
): DraftCutState = when (action) {
    is DraftCutAction.PickWorkspaceFolder -> {
        state.copy(bannerMessage = "Opening folder picker…")
    }

    is DraftCutAction.WorkspaceFolderLoaded -> {
        val chosenSceneId = action.initialSelectedSceneId
            ?: findFirstSceneNode(action.treeNodes)?.id
        val chosenScene = chosenSceneId?.let { findSceneNode(action.treeNodes, it) }
        val nextSuggested = computeNextSuggestedSceneFileName(action.treeNodes)

        state.copy(
            project = action.project.copy(
                suggestedNextSceneFileName = nextSuggested
            ),
            treeNodes = action.treeNodes,
            selectedSceneId = chosenScene?.id,
            scriptEditor = chosenScene?.toInitialScriptEditorState(),
            storyboard = null,
            bannerMessage = null
        )
    }

    is DraftCutAction.CreateNewScene -> {
        val normalizedName = ensureTxtExtension(action.fileName.trim())
        if (normalizedName.isBlank() || normalizedName == ".txt") {
            state.copy(bannerMessage = "Enter a valid scene file name.")
        } else {
            val newSceneId = "scene_${normalizedName}_${System.currentTimeMillis()}"
            val newScene = TreeNode.SceneNode(
                id = newSceneId,
                parentFolderId = action.parentFolderId,
                txtFileName = normalizedName,
                mp3FileName = null,
                txtUriString = "",
                mp3UriString = null,
                sortOrder = nextSortOrder(state.treeNodes, action.parentFolderId),
                syncStatus = Mp3SyncStatus.NO_MP3,
                hasUnsavedChanges = false,
                audioDurationMs = null,
                cueCount = 0,
                hasOutOfBoundsCues = false
            )
            val updatedTree = insertSceneIntoTree(
                nodes = state.treeNodes,
                parentFolderId = action.parentFolderId,
                newScene = newScene
            )
            val updatedProject = state.project?.copy(
                suggestedNextSceneFileName = computeNextSuggestedSceneFileName(updatedTree)
            )

            state.copy(
                project = updatedProject,
                treeNodes = updatedTree,
                selectedSceneId = newScene.id,
                scriptEditor = newScene.toInitialScriptEditorState(draftText = action.initialText),
                storyboard = null,
                bannerMessage = "Created $normalizedName"
            )
        }
    }

    is DraftCutAction.BatchGenerateMissingOrStaleMp3 -> {
        val pendingCount = countScenesNeedingMp3(state.treeNodes)
        if (pendingCount == 0) {
            state.copy(bannerMessage = "All scene MP3 files are already up to date.")
        } else {
            state.copy(bannerMessage = "Queued MP3 generation for $pendingCount scene(s).")
        }
    }

    else -> state
}

// --- A1 Pure Helpers ---

private fun ensureTxtExtension(rawName: String): String {
    if (rawName.isBlank()) return ""
    return if (rawName.endsWith(".txt", ignoreCase = true)) rawName else "$rawName.txt"
}

private fun nextSortOrder(nodes: List<TreeNode>, parentFolderId: String?): Int {
    val siblings = if (parentFolderId == null) {
        nodes
    } else {
        (findFolderNode(nodes, parentFolderId)?.children) ?: emptyList()
    }
    return (siblings.maxOfOrNull { it.sortOrder } ?: -1) + 1
}

private fun computeNextSuggestedSceneFileName(nodes: List<TreeNode>): String {
    val maxPrefix = collectAllScenes(nodes)
        .mapNotNull { scene ->
            val prefix = scene.txtFileName.substringBefore("_", missingDelimiterValue = "")
                .substringBefore("-", missingDelimiterValue = "")
                .substringBefore(".", missingDelimiterValue = "")
            prefix.toIntOrNull()
        }
        .maxOrNull() ?: 0

    val nextNumber = (maxPrefix + 1).toString().padStart(2, '0')
    return "${nextNumber}_scene.txt"
}

private fun collectAllScenes(nodes: List<TreeNode>): List<TreeNode.SceneNode> {
    val result = mutableListOf<TreeNode.SceneNode>()
    for (node in nodes) {
        when (node) {
            is TreeNode.SceneNode -> result += node
            is TreeNode.FolderNode -> result += collectAllScenes(node.children)
        }
    }
    return result
}

private fun countScenesNeedingMp3(nodes: List<TreeNode>): Int =
    collectAllScenes(nodes).count {
        it.syncStatus == Mp3SyncStatus.NO_MP3 || it.syncStatus == Mp3SyncStatus.MP3_STALE
    }

private fun findFirstSceneNode(nodes: List<TreeNode>): TreeNode.SceneNode? {
    for (node in nodes) {
        when (node) {
            is TreeNode.SceneNode -> return node
            is TreeNode.FolderNode -> {
                val nested = findFirstSceneNode(node.children)
                if (nested != null) return nested
            }
        }
    }
    return null
}

private fun findSceneNode(nodes: List<TreeNode>, sceneId: String): TreeNode.SceneNode? {
    for (node in nodes) {
        when (node) {
            is TreeNode.SceneNode -> if (node.id == sceneId) return node
            is TreeNode.FolderNode -> {
                val found = findSceneNode(node.children, sceneId)
                if (found != null) return found
            }
        }
    }
    return null
}

private fun findFolderNode(nodes: List<TreeNode>, folderId: String): TreeNode.FolderNode? {
    for (node in nodes) {
        if (node is TreeNode.FolderNode) {
            if (node.id == folderId) return node
            val found = findFolderNode(node.children, folderId)
            if (found != null) return found
        }
    }
    return null
}

private fun insertSceneIntoTree(
    nodes: List<TreeNode>,
    parentFolderId: String?,
    newScene: TreeNode.SceneNode
): List<TreeNode> {
    if (parentFolderId == null) {
        return nodes + newScene
    }
    return nodes.map { node ->
        if (node is TreeNode.FolderNode) {
            if (node.id == parentFolderId) {
                node.copy(children = node.children + newScene)
            } else {
                node.copy(children = insertSceneIntoTree(node.children, parentFolderId, newScene))
            }
        } else {
            node
        }
    }
}

private fun TreeNode.SceneNode.toInitialScriptEditorState(
    draftText: String = ""
): ScriptEditorState = ScriptEditorState(
    sceneId = id,
    fileName = txtFileName,
    persistedText = draftText,
    draftText = draftText,
    saveState = DraftSaveState.SAVED,
    syncStatus = syncStatus,
    wordCount = 0,
    charCount = draftText.length,
    estimatedDurationMs = 0L,
    actualMp3DurationMs = audioDurationMs,
    isGeneratingMp3 = false,
    lastErrorMessage = null
)

// ============================================================================
// Append future feature reducers (A2..C2) below
// ============================================================================
