package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.data.model.BreathingPreset

@Entity(tableName = "breathing_presets")
data class BreathingPresetEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val subtitle: String,
    val inhaleSec: Int,
    val holdInternalSec: Int,
    val exhaleSec: Int,
    val holdExternalSec: Int,
    val defaultRounds: Int,
    val isBuiltIn: Boolean,
    val createdAtEpochMs: Long = System.currentTimeMillis(),
)

fun BreathingPresetEntity.toDomain(): BreathingPreset = BreathingPreset(
    id = id,
    name = name,
    subtitle = subtitle,
    inhaleSec = inhaleSec,
    holdInternalSec = holdInternalSec,
    exhaleSec = exhaleSec,
    holdExternalSec = holdExternalSec,
    defaultRounds = defaultRounds,
    isBuiltIn = isBuiltIn,
)

fun BreathingPreset.toEntity(): BreathingPresetEntity = BreathingPresetEntity(
    id = id,
    name = name,
    subtitle = subtitle,
    inhaleSec = inhaleSec,
    holdInternalSec = holdInternalSec,
    exhaleSec = exhaleSec,
    holdExternalSec = holdExternalSec,
    defaultRounds = defaultRounds,
    isBuiltIn = isBuiltIn,
)
