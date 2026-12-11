package com.draftcut.app.core.data.local

import androidx.room.TypeConverter
import com.draftcut.app.core.model.AspectRatioPreset
import com.draftcut.app.core.model.EditorMode

class DraftCutConverters {

    @TypeConverter
    fun fromEditorMode(value: EditorMode): String = value.name

    @TypeConverter
    fun toEditorMode(value: String): EditorMode =
        runCatching { EditorMode.valueOf(value) }.getOrDefault(EditorMode.SCRIPT)

    @TypeConverter
    fun fromAspectRatioPreset(value: AspectRatioPreset): String = value.name

    @TypeConverter
    fun toAspectRatioPreset(value: String): AspectRatioPreset =
        runCatching { AspectRatioPreset.valueOf(value) }.getOrDefault(AspectRatioPreset.LANDSCAPE_16_9)
}
