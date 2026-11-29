package com.android3105.data.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Delete
import androidx.room.Update
import com.android3105.data.model.MagiskModule
import kotlinx.coroutines.flow.Flow

@Dao
interface MagiskModuleDao {
    @Query("SELECT * FROM magisk_modules ORDER BY name ASC")
    fun getAllModules(): Flow<List<MagiskModule>>

    @Query("SELECT * FROM magisk_modules WHERE isInstalled = 1 ORDER BY name ASC")
    fun getInstalledModules(): Flow<List<MagiskModule>>

    @Query("SELECT * FROM magisk_modules WHERE isEnabled = 1 ORDER BY name ASC")
    fun getEnabledModules(): Flow<List<MagiskModule>>

    @Query("SELECT * FROM magisk_modules WHERE id = :id")
    suspend fun getModuleById(id: String): MagiskModule?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertModule(module: MagiskModule): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertModules(modules: List<MagiskModule>)

    @Update
    suspend fun updateModule(module: MagiskModule): Int

    @Delete
    suspend fun deleteModule(module: MagiskModule)

    @Query("DELETE FROM magisk_modules WHERE id = :id")
    suspend fun deleteModuleById(id: String): Int

    @Query("UPDATE magisk_modules SET isInstalled = :installed, isEnabled = :enabled, installPath = :path, installDate = :date WHERE id = :id")
    suspend fun updateModuleStatus(id: String, installed: Boolean, enabled: Boolean, path: String?, date: Long): Int
}
