package com.woofon.data.db.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.woofon.data.models.KeyModel
import kotlinx.coroutines.flow.Flow

@Dao
interface KeyDao {
    @Query("SELECT * FROM keys")
    fun getKeys(): Flow<List<KeyModel>>

    @Insert
    suspend fun addKey(key: KeyModel)

    @Update
    suspend fun updateKey(key: KeyModel)

    @Delete
    suspend fun deleteKey(key: List<KeyModel>)
}
