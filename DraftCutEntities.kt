package com.draftcut.app.core.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.draftcut.app.core.model.AspectRatioPreset
import com.draftcut.app.core.model.EditorMode

@Entity(tableName = "projects")
data class ProjectEntity(
    @PrimaryKey
    val projectId: String,
    val rootUriString: String,
    val displayName: String,
    val activeSceneId: String? = null,
    val activeMode: EditorMode = EditorMode.SCRIPT,
    val aspectRatio: AspectRatioPreset = AspectRatioPreset.LANDSCAPE_16_9,
    val totalDurationMs: Long = 0L,
    val lastScannedAtEpochMs: Long = 0L,
    val updatedAtEpochMs: Long = 0L
)

@Entity(
    tableName = "folder_nodes",
    foreignKeys = [
        ForeignKey(
            entity = ProjectEntity::class,
            parentColumns = ["projectId"],
            childColumns = ["projectId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["projectId"]),
        Index(value = ["projectId", "parentFolderId", "sortOrder"])
    ]
)
data class FolderNodeEntity(
    @PrimaryKey
    val folderId: String,
    val projectId: String,
    val parentFolderId: String? = null,
    val name: String,
    val relativePath: String,
    val sortOrder: Int,
    val isExpanded: Boolean = true,
    val totalChildMp3DurationMs: Long = 0L
)

@Entity(
    tableName = "scene_nodes",
    foreignKeys = [
        ForeignKey(
            entity = ProjectEntity::class,
            parentColumns = ["projectId"],
            childColumns = ["projectId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["projectId"]),
        Index(value = ["projectId", "parentFolderId", "sortOrder"]),
        Index(value = ["txtUriString"], unique = true)
    ]
)
data class SceneNodeEntity(
    @PrimaryKey
    val sceneId: String,
    val projectId: String,
    val parentFolderId: String? = null,
    val txtFileName: String,
    val mp3FileName: String? = null,
    val txtUriString: String,
    val mp3UriString: String? = null,
    val sortOrder: Int,
    val persistedTextHash: String = "",
    val generatedFromTextHash: String? = null,
    val audioDurationMs: Long? = null,
    val waveformPeaksJson: String? = null,
    val silenceValleysJson: String? = null
)

@Entity(
    tableName = "image_cues",
    foreignKeys = [
        ForeignKey(
            entity = SceneNodeEntity::class,
            parentColumns = ["sceneId"],
            childColumns = ["sceneId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["sceneId"]),
        Index(value = ["sceneId", "sortOrder", "startTimeMs"])
    ]
)
data class ImageCueEntity(
    @PrimaryKey
    val cueId: String,
    val sceneId: String,
    val imageUriString: String,
    val imageFileName: String,
    val startTimeMs: Long,
    val endTimeMs: Long,
    val isOutOfBounds: Boolean = false,
    val sortOrder: Int,
    val noteOrPrompt: String = ""
)
