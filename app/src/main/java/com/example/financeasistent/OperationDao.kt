package com.example.financeasistent.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface OperationDao {
    @Insert
    suspend fun insert(operation: OperationEntity)

    @Query("SELECT * FROM operations")
    suspend fun getAll(): List<OperationEntity>

    @Query("SELECT * FROM operations WHERE type = :type")
    suspend fun getByType(type: String): List<OperationEntity>

    @Query("DELETE FROM operations")
    suspend fun clearAll()
}
