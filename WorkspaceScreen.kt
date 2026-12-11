package com.draftcut.app.feature.workspace

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun WorkspaceScreen(
    modifier: Modifier = Modifier,
    viewModel: WorkspaceViewModel = viewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    WorkspaceContent(
        state = state,
        onEvent = viewModel::onEvent,
        modifier = modifier
    )
}

@Composable
fun WorkspaceContent(
    state: WorkspaceUiState,
    onEvent: (WorkspaceEvent) -> Unit,
    modifier: Modifier = Modifier
) {
    val selectedScene = state.scenes.firstOrNull { it.id == state.selectedSceneId }

    Box(modifier = modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .alpha(if (state.isGeneratingMp3) 0.45f else 1f)
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            LeftPanePlaceholder(
                scenes = state.scenes,
                selectedSceneId = state.selectedSceneId,
                onSelectScene = { onEvent(WorkspaceEvent.SelectScene(it)) },
                modifier = Modifier
                    .weight(0.38f)
                    .fillMaxHeight()
            )

            RightPanePlaceholder(
                selectedScene = selectedScene,
                activeMode = state.activeMode,
                onSwitchMode = { onEvent(WorkspaceEvent.SwitchMode(it)) },
                modifier = Modifier
                    .weight(0.62f)
                    .fillMaxHeight()
            )
        }

        if (state.noMp3PromptVisible && selectedScene != null) {
            NoMp3StoryboardDialog(
                fileName = selectedScene.title,
                onGenerateAndOpen = { onEvent(WorkspaceEvent.ConfirmGenerateAndOpenStoryboard) },
                onStayInScript = { onEvent(WorkspaceEvent.DismissNoMp3Prompt) }
            )
        }

        if (state.isGeneratingMp3) {
            Surface(
                modifier = Modifier.align(Alignment.Center),
                tonalElevation = 6.dp,
                shape = MaterialTheme.shapes.medium
            ) {
                Row(
                    modifier = Modifier.padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircularProgressIndicator()
                    Spacer(modifier = Modifier.width(16.dp))
                    Text("Generating MP3…")
                }
            }
        }
    }
}

@Composable
private fun LeftPanePlaceholder(
    scenes: List<SampleSceneItem>,
    selectedSceneId: String?,
    onSelectScene: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = "Folder Tree (Skeleton)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(8.dp))
            LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                items(scenes, key = { it.id }) { scene ->
                    val isSelected = scene.id == selectedSceneId
                    Surface(
                        onClick = { onSelectScene(scene.id) },
                        shape = MaterialTheme.shapes.small,
                        color = if (isSelected) {
                            MaterialTheme.colorScheme.secondaryContainer
                        } else {
                            MaterialTheme.colorScheme.surface
                        },
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = scene.title,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                            Text(
                                text = scene.syncStatus.name,
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RightPanePlaceholder(
    selectedScene: SampleSceneItem?,
    activeMode: EditorMode,
    onSwitchMode: (EditorMode) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = selectedScene?.title ?: "No file selected",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = activeMode == EditorMode.SCRIPT,
                        onClick = { onSwitchMode(EditorMode.SCRIPT) },
                        label = { Text("Script Mode") }
                    )
                    FilterChip(
                        selected = activeMode == EditorMode.STORYBOARD,
                        onClick = { onSwitchMode(EditorMode.STORYBOARD) },
                        label = { Text("Storyboard Mode") }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Surface(
                modifier = Modifier.fillMaxSize(),
                shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.padding(16.dp)
                ) {
                    val label = when (activeMode) {
                        EditorMode.SCRIPT -> "Script Mode Placeholder (${selectedScene?.title ?: "none"})"
                        EditorMode.STORYBOARD -> "Storyboard Mode Placeholder (${selectedScene?.title ?: "none"})"
                    }
                    Text(text = label, style = MaterialTheme.typography.bodyLarge)
                }
            }
        }
    }
}

@Composable
private fun NoMp3StoryboardDialog(
    fileName: String,
    onGenerateAndOpen: () -> Unit,
    onStayInScript: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onStayInScript,
        title = { Text("No MP3 Found") },
        text = {
            Text("\"$fileName\" has no MP3 yet. Generate MP3 and open Storyboard Mode?")
        },
        confirmButton = {
            Button(onClick = onGenerateAndOpen) {
                Text("Generate & Open")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onStayInScript) {
                Text("Stay in Script Mode")
            }
        }
    )
}

@Preview(showBackground = true, widthDp = 960, heightDp = 540)
@Composable
private fun WorkspaceContentPreview() {
    MaterialTheme {
        WorkspaceContent(
            state = WorkspaceUiState(),
            onEvent = {}
        )
    }
}
