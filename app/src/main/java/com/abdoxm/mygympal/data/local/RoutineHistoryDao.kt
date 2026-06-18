package com.abdoxm.mygympal.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.abdoxm.mygympal.data.model.RoutineHistory
import kotlinx.coroutines.flow.Flow

@Dao
interface RoutineHistoryDao {
    @Query("SELECT * FROM routine_history ORDER BY completionDate DESC")
    fun getAllHistory(): Flow<List<RoutineHistory>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHistory(history: RoutineHistory): Long
    
    @Query("DELETE FROM routine_history WHERE id = :id")
    suspend fun deleteHistory(id: Long)
}
