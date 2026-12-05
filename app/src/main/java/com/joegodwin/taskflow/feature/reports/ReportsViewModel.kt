package com.joegodwin.taskflow.feature.reports

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.joegodwin.taskflow.core.common.Resource
import com.joegodwin.taskflow.domain.model.Task
import com.joegodwin.taskflow.domain.model.TaskPriority
import com.joegodwin.taskflow.domain.repository.TaskRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Calendar

/**
 * UI State for the Reports screen.
 */
data class ReportsUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val tasks: List<Task> = emptyList(),
    val weekAgoTasks: List<Task> = emptyList(),
    val weekAgoCompleted: Int = 0,
    val reportData: ReportData = ReportData()
)

data class ReportData(
    val totalTasks: Int = 0,
    val completedTasks: Int = 0,
    val pendingTasks: Int = 0,
    val completionRate: Float = 0f,       // 0.0 - 100.0
    val highPriorityCount: Int = 0,
    val mediumPriorityCount: Int = 0,
    val lowPriorityCount: Int = 0,
    val streakDays: Int = 0,
    val bestDay: DayReport? = null
)

data class DayReport(
    val date: Long,
    val completedCount: Int
)

/**
 * ViewModel for Reports screen, backed by the shared [TaskRepository].
 */
class ReportsViewModel(
    private val taskRepository: TaskRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ReportsUiState())
    val uiState: StateFlow<ReportsUiState> = _uiState.asStateFlow()

    init {
        observeTasks()
    }

    private fun observeTasks() {
        viewModelScope.launch {
            taskRepository.getTasks().collect { resource ->
                when (resource) {
                    is Resource.Loading -> {
                        _uiState.update { it.copy(isLoading = true) }
                    }
                    is Resource.Success -> {
                        val tasks = resource.data
                        val (weekAgoTasks, weekAgoCompleted, reportData) = withContext(Dispatchers.Default) {
                            val weekAgo = getWeekAgoTimestamp()
                            val recentTasks = tasks.filter { getTaskDate(it) >= weekAgo }
                            val recentCompleted = recentTasks.count { it.isCompleted }
                            Triple(recentTasks, recentCompleted, calculateReportData(tasks, recentTasks))
                        }

                        _uiState.update {
                            it.copy(
                                tasks = tasks,
                                weekAgoTasks = weekAgoTasks,
                                weekAgoCompleted = weekAgoCompleted,
                                isLoading = false,
                                errorMessage = null,
                                reportData = reportData
                            )
                        }
                    }
                    is Resource.Error -> {
                        _uiState.update {
                            it.copy(
                                isLoading = false,
                                errorMessage = resource.message
                            )
                        }
                    }
                }
            }
        }
    }

    private fun getTaskDate(task: Task): Long {
        return when {
            task.dueDate != null && task.dueDate > 0L -> task.dueDate
            task.createdAt > 0L -> task.createdAt
            else -> System.currentTimeMillis()
        }
    }

    private fun calculateReportData(allTasks: List<Task>, weekAgoTasks: List<Task>): ReportData {
        val totalTasks = allTasks.size
        val completedTasks = allTasks.count { it.isCompleted }
        val pendingTasks = totalTasks - completedTasks
        val completionRate = if (totalTasks > 0) (completedTasks * 100f / totalTasks) else 0f

        val highPriorityCount = allTasks.count { it.priority == TaskPriority.HIGH }
        val mediumPriorityCount = allTasks.count { it.priority == TaskPriority.MEDIUM }
        val lowPriorityCount = allTasks.count { it.priority == TaskPriority.LOW }

        val streakDays = calculateStreakDays(allTasks)
        val bestDay = findBestDay(allTasks)

        return ReportData(
            totalTasks = totalTasks,
            completedTasks = completedTasks,
            pendingTasks = pendingTasks,
            completionRate = completionRate,
            highPriorityCount = highPriorityCount,
            mediumPriorityCount = mediumPriorityCount,
            lowPriorityCount = lowPriorityCount,
            streakDays = streakDays,
            bestDay = bestDay
        )
    }

    private fun getWeekAgoTimestamp(): Long {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        calendar.add(Calendar.DAY_OF_YEAR, -6) // 7-day rolling window including today
        return calendar.timeInMillis
    }

    private fun calculateStreakDays(tasks: List<Task>): Int {
        if (tasks.isEmpty()) return 0

        // Group completed tasks by normalized date (midnight)
        val completedByDate = tasks
            .filter { it.isCompleted }
            .groupBy {
                val cal = Calendar.getInstance()
                cal.timeInMillis = getTaskDate(it)
                cal.set(Calendar.HOUR_OF_DAY, 0)
                cal.set(Calendar.MINUTE, 0)
                cal.set(Calendar.SECOND, 0)
                cal.set(Calendar.MILLISECOND, 0)
                cal.timeInMillis
            }

        if (completedByDate.isEmpty()) return 0

        var streak = 0
        val checkDate = Calendar.getInstance()
        checkDate.set(Calendar.HOUR_OF_DAY, 0)
        checkDate.set(Calendar.MINUTE, 0)
        checkDate.set(Calendar.SECOND, 0)
        checkDate.set(Calendar.MILLISECOND, 0)

        // If today has no completed tasks yet, check from yesterday so active streak is not lost mid-day
        if (!completedByDate.containsKey(checkDate.timeInMillis)) {
            checkDate.add(Calendar.DAY_OF_YEAR, -1)
        }

        while (true) {
            val dateKey = checkDate.timeInMillis
            if (completedByDate.containsKey(dateKey) && completedByDate[dateKey]!!.isNotEmpty()) {
                streak++
                checkDate.add(Calendar.DAY_OF_YEAR, -1)
            } else {
                break
            }
        }

        return streak
    }

    private fun findBestDay(tasks: List<Task>): DayReport? {
        if (tasks.isEmpty()) return null

        val completedByDate = tasks
            .filter { it.isCompleted }
            .groupBy {
                val cal = Calendar.getInstance()
                cal.timeInMillis = getTaskDate(it)
                cal.set(Calendar.HOUR_OF_DAY, 0)
                cal.set(Calendar.MINUTE, 0)
                cal.set(Calendar.SECOND, 0)
                cal.set(Calendar.MILLISECOND, 0)
                cal.timeInMillis
            }

        if (completedByDate.isEmpty()) return null

        val bestDayEntry = completedByDate.maxByOrNull { it.value.size }
        return bestDayEntry?.let {
            DayReport(it.key, it.value.size)
        }
    }

    fun refresh() {
        viewModelScope.launch {
            taskRepository.refreshTasks()
        }
    }
}

class ReportsViewModelFactory(
    private val taskRepository: TaskRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return ReportsViewModel(taskRepository) as T
    }
}
