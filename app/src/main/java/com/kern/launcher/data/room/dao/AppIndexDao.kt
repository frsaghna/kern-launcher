package com.kern.launcher.data.room.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.kern.launcher.data.room.entity.AppIndexEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AppIndexDao {
    @Query("SELECT * FROM app_index")
    fun observeAll(): Flow<List<AppIndexEntity>>

    @Query("SELECT * FROM app_index")
    suspend fun getAll(): List<AppIndexEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(apps: List<AppIndexEntity>)

    @Query("DELETE FROM app_index WHERE packageName IN (:packageNames)")
    suspend fun deleteByPackages(packageNames: List<String>)

    @Query("DELETE FROM app_index")
    suspend fun clear()
}
