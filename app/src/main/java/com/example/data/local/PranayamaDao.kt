package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PranayamaDao {
    @Query("SELECT * FROM breathing_presets ORDER BY isBuiltIn DESC, createdAtEpochMs ASC")
    fun observePresets(): Flow<List<BreathingPresetEntity>>

    @Query("SELECT COUNT(*) FROM breathing_presets")
    suspend fun getPresetCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPreset(preset: BreathingPresetEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPresets(presets: List<BreathingPresetEntity>)

    @Query("DELETE FROM breathing_presets WHERE id = :id AND isBuiltIn = 0")
    suspend fun deleteCustomPreset(id: Long)

    @Query("SELECT * FROM practice_sessions ORDER BY completedAtEpochMs DESC")
    fun observeSessions(): Flow<List<PracticeSessionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: PracticeSessionEntity): Long

    @Query("DELETE FROM practice_sessions WHERE id = :id")
    suspend fun deleteSession(id: Long)
}
