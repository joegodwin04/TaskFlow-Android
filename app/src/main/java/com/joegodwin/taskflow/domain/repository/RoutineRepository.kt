package com.joegodwin.taskflow.domain.repository

import com.joegodwin.taskflow.core.common.Resource
import com.joegodwin.taskflow.domain.model.Routine
import kotlinx.coroutines.flow.Flow

/** Contract for routine management operations. */
interface RoutineRepository {

    fun getRoutines(): Flow<Resource<List<Routine>>>

    suspend fun getRoutineById(id: String): Resource<Routine>

    suspend fun createRoutine(routine: Routine): Resource<Routine>

    suspend fun updateRoutine(routine: Routine): Resource<Routine>

    suspend fun deleteRoutine(id: String): Resource<Unit>
}
