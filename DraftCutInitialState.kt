package com.draftcut.app.core.model

object DraftCutInitialState {
    val empty: DraftCutState = DraftCutState()

    val sampleWorkspace: DraftCutState = DraftCutState(
        project = WorkspaceProject(
            rootUriString = "content://com.android.externalstorage.documents/tree/primary%3ADraftCutSample",
            displayName = "DraftCutSample",
            suggestedNextSceneFileName = "04_scene.txt"
        ),
        selectedSceneId = "scene_01",
        treeNodes = listOf(
            TreeNode.SceneNode(
                id = "scene_01",
                parentFolderId = null,
                txtFileName = "01_hook.txt",
                mp3FileName = "01_hook.mp3",
                txtUriString = "content://example/01_hook.txt",
                mp3UriString = "content://example/01_hook.mp3",
                sortOrder = 0,
                syncStatus = Mp3SyncStatus.MP3_SYNCED,
                audioDurationMs = 12_000L
            ),
            TreeNode.SceneNode(
                id = "scene_02",
                parentFolderId = null,
                txtFileName = "02_concept.txt",
                txtUriString = "content://example/02_concept.txt",
                sortOrder = 1,
                syncStatus = Mp3SyncStatus.NO_MP3
            ),
            TreeNode.SceneNode(
                id = "scene_03",
                parentFolderId = null,
                txtFileName = "03_example.txt",
                mp3FileName = "03_example.mp3",
                txtUriString = "content://example/03_example.txt",
                mp3UriString = "content://example/03_example.mp3",
                sortOrder = 2,
                syncStatus = Mp3SyncStatus.MP3_STALE,
                audioDurationMs = 18_500L
            )
        )
    )
}


