package com.draftcut.app.core.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface DraftCutDao {

    // --- Projects ---

    @Query("SELECT * FROM projects ORDER BY updatedAtEpochMs DESC")
    fun observeProjects(): Flow<List<ProjectEntity>>

    @Query("SELECT * FROM projects WHERE projectId = :projectId LIMIT 1")
    suspend fun getProjectById(projectId: String): ProjectEntity?

    @Query("SELECT * FROM projects WHERE rootUriString = :rootUriString LIMIT 1")
    suspend fun getProjectByRootUri(rootUriString: String): ProjectEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProject(project: ProjectEntity)

    @Update
    suspend fun updateProject(project: ProjectEntity)

    // --- Folder Nodes ---

    @Query("SELECT * FROM folder_nodes WHERE projectId = :projectId ORDER BY sortOrder ASC, name ASC")
    fun observeFolders(projectId: String): Flow<List<FolderNodeEntity>>

    @Query("SELECT * FROM folder_nodes WHERE projectId = :projectId ORDER BY sortOrder ASC, name ASC")
    suspend fun getFolders(projectId: String): List<FolderNodeEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertFolders(folders: List<FolderNodeEntity>)

    @Query("UPDATE folder_nodes SET isExpanded = :isExpanded WHERE folderId = :folderId")
    suspend fun setFolderExpanded(folderId: String, isExpanded: Boolean)

    @Query("DELETE FROM folder_nodes WHERE projectId = :projectId")
    suspend fun deleteFoldersForProject(projectId: String)

    // --- Scene Nodes ---

    @Query("SELECT * FROM scene_nodes WHERE projectId = :projectId ORDER BY sortOrder ASC, txtFileName ASC")
    fun observeScenes(projectId: String): Flow<List<SceneNodeEntity>>

    @Query("SELECT * FROM scene_nodes WHERE projectId = :projectId ORDER BY sortOrder ASC, txtFileName ASC")
    suspend fun getScenes(projectId: String): List<SceneNodeEntity>

    @Query("SELECT * FROM scene_nodes WHERE sceneId = :sceneId LIMIT 1")
    suspend fun getSceneById(sceneId: String): SceneNodeEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertScene(scene: SceneNodeEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertScenes(scenes: List<SceneNodeEntity>)

    @Query("DELETE FROM scene_nodes WHERE projectId = :projectId")
    suspend fun deleteScenesForProject(projectId: String)

    // --- Image Cues ---

    @Query("SELECT * FROM image_cues WHERE sceneId = :sceneId ORDER BY sortOrder ASC, startTimeMs ASC")
    fun observeCuesForScene(sceneId: String): Flow<List<ImageCueEntity>>

    @Query("SELECT * FROM image_cues WHERE sceneId = :sceneId ORDER BY sortOrder ASC, startTimeMs ASC")
    suspend fun getCuesForScene(sceneId: String): List<ImageCueEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCue(cue: ImageCueEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCues(cues: List<ImageCueEntity>)

    @Query("DELETE FROM image_cues WHERE cueId = :cueId")
    suspend fun deleteCueById(cueId: String)

    @Query("DELETE FROM image_cues WHERE sceneId = :sceneId")
    suspend fun deleteCuesForScene(sceneId: String)

    // --- Atomic Tree Replacement ---

    @Transaction
    suspend fun replaceWorkspaceTree(
        project: ProjectEntity,
        folders: List<FolderNodeEntity>,
        scenes: List<SceneNodeEntity>
    ) {
        upsertProject(project)
        deleteFoldersForProject(project.projectId)
        deleteScenesForProject(project.projectId)
        if (folders.isNotEmpty()) upsertFolders(folders)
        if (scenes.isNotEmpty()) upsertScenes(scenes)
    }
}
