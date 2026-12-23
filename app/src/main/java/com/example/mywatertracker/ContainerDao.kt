package com.example.mywatertracker

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ContainerDao {
    @Query("SELECT * FROM container_table ORDER BY name COLLATE NOCASE")
    fun getAll(): Flow<List<ContainerEntity>>

    @Insert
    suspend fun insert(container: ContainerEntity)

    @Update
    suspend fun update(container: ContainerEntity)

    @Delete
    suspend fun delete(container: ContainerEntity)
}
