package com.kern.launcher.data.room.dao

import androidx.room.Dao
import androidx.room.Query
import com.kern.launcher.data.room.entity.LegacyNoteEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface LegacyNoteDao {
    @Query("SELECT COUNT(*) FROM legacy_notes")
    fun observeCount(): Flow<Int>

    @Query("SELECT * FROM legacy_notes ORDER BY createdAt ASC")
    suspend fun getAll(): List<LegacyNoteEntity>

    @Query("DELETE FROM legacy_notes")
    suspend fun clear()
}
