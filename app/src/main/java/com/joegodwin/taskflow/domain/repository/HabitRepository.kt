package com.joegodwin.taskflow.domain.repository

import com.joegodwin.taskflow.core.common.Resource
import com.joegodwin.taskflow.domain.model.Habit
import kotlinx.coroutines.flow.Flow

/** Contract for habit tracking operations. */
interface HabitRepository {

    fun getHabits(): Flow<Resource<List<Habit>>>

    suspend fun getHabitById(id: String): Resource<Habit>

    suspend fun createHabit(title: String, description: String?): Resource<Habit>

    suspend fun updateHabit(habit: Habit): Resource<Habit>

    suspend fun deleteHabit(id: String): Resource<Unit>

    suspend fun markHabitComplete(id: String): Resource<Habit>
}
