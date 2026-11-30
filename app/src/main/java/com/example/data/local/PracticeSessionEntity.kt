package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.data.model.MoodTag
import com.example.data.model.PracticeSession
import com.example.data.model.SessionMode

@Entity(tableName = "practice_sessions")
data class PracticeSessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val completedAtEpochMs: Long,
    val title: String,
    val mode: String,
    val ratioSummary: String,
    val roundsCompleted: Int,
    val durationSec: Int,
    val moodTag: String?,
)

fun PracticeSessionEntity.toDomain(): PracticeSession = PracticeSession(
    id = id,
    completedAtEpochMs = completedAtEpochMs,
    title = title,
    mode = runCatching { SessionMode.valueOf(mode) }.getOrDefault(SessionMode.TIMER),
    ratioSummary = ratioSummary,
    roundsCompleted = roundsCompleted,
    durationSec = durationSec,
    moodTag = moodTag?.let { raw -> runCatching { MoodTag.valueOf(raw) }.getOrNull() },
)

fun PracticeSession.toEntity(): PracticeSessionEntity = PracticeSessionEntity(
    id = id,
    completedAtEpochMs = completedAtEpochMs,
    title = title,
    mode = mode.name,
    ratioSummary = ratioSummary,
    roundsCompleted = roundsCompleted,
    durationSec = durationSec,
    moodTag = moodTag?.name,
)
