package com.aappultra56projihhmyroh.toneshifter.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface ToneShiftDao {
    @Query("SELECT * FROM tone_shifts ORDER BY timestamp DESC")
    fun getAllHistory(): Flow<List<ToneShiftEntity>>

    @Query("SELECT * FROM tone_shifts WHERE isSaved = 1 ORDER BY timestamp DESC")
    fun getSavedShifts(): Flow<List<ToneShiftEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(toneShift: ToneShiftEntity)

    @Update
    suspend fun update(toneShift: ToneShiftEntity)

    @Delete
    suspend fun delete(toneShift: ToneShiftEntity)

    @Query("DELETE FROM tone_shifts WHERE isSaved = 0")
    suspend fun clearHistory()

    @Query("DELETE FROM tone_shifts")
    suspend fun deleteAllData()
}