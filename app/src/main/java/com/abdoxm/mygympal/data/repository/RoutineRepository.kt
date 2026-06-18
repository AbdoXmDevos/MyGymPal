package com.abdoxm.mygympal.data.repository

import com.abdoxm.mygympal.data.local.RoutineDao
import com.abdoxm.mygympal.data.local.RoutineHistoryDao
import com.abdoxm.mygympal.data.model.Routine
import com.abdoxm.mygympal.data.model.RoutineHistory
import kotlinx.coroutines.flow.Flow

class RoutineRepository(
    private val routineDao: RoutineDao,
    private val routineHistoryDao: RoutineHistoryDao
) {
    val allRoutines: Flow<List<Routine>> = routineDao.getAllRoutines()
    val allHistory: Flow<List<RoutineHistory>> = routineHistoryDao.getAllHistory()

    suspend fun getRoutineById(id: Long): Routine? {
        return routineDao.getRoutineById(id)
    }

    suspend fun insertRoutine(routine: Routine): Long {
        return routineDao.insertRoutine(routine)
    }

    suspend fun deleteRoutine(routine: Routine) {
        routineDao.deleteRoutine(routine)
    }

    suspend fun updateRoutine(routine: Routine) {
        routineDao.updateRoutine(routine)
    }

    suspend fun insertRoutineHistory(history: RoutineHistory) {
        routineHistoryDao.insertHistory(history)
    }

    suspend fun deleteHistory(id: Long) {
        routineHistoryDao.deleteHistory(id)
    }
}
