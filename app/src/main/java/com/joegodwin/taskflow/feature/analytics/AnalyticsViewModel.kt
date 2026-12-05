package com.joegodwin.taskflow.feature.analytics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.joegodwin.taskflow.core.common.Resource
import com.joegodwin.taskflow.domain.model.Goal
import com.joegodwin.taskflow.domain.model.Task
import com.joegodwin.taskflow.domain.repository.GoalRepository
import com.joegodwin.taskflow.domain.repository.TaskRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.TextStyle
import java.time.temporal.TemporalAdjusters
import java.util.Locale

data class DailyCategoryCounts(
    val dayOfWeek: DayOfWeek,
    val label: String,
    val work: Int = 0,
    val personal: Int = 0,
    val learning: Int = 0,
    val other: Int = 0
) {
    val total: Int get() = work + personal + learning + other
}

data class CategoryBreakdownItem(
    val key: String,
    val label: String,
    val completedCount: Int,
    val percentage: Int
)

data class BestDaySummary(
    val dayLabel: String,
    val count: Int
)

data class AnalyticsUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val totalTasks: Int = 0,
    val totalCompletedTasks: Int = 0,
    val completedThisWeek: Int = 0,
    val completionRatePercent: Int = 0,
    val bestDay: BestDaySummary? = null,
    val weeklyActivity: List<DailyCategoryCounts> = defaultEmptyWeek(),
    val categoryBreakdown: List<CategoryBreakdownItem> = defaultCategoryBreakdown(),
    val goals: List<Goal> = emptyList(),
    val hasAnyTasks: Boolean = false
)

private fun defaultEmptyWeek(): List<DailyCategoryCounts> {
    return DayOfWeek.entries.map { day ->
        DailyCategoryCounts(
            dayOfWeek = day,
            label = day.getDisplayName(TextStyle.SHORT, Locale.getDefault())
        )
    }
}

private fun defaultCategoryBreakdown(): List<CategoryBreakdownItem> {
    return listOf(
        CategoryBreakdownItem("work", "Work", 0, 0),
        CategoryBreakdownItem("personal", "Personal", 0, 0),
        CategoryBreakdownItem("learning", "Learning", 0, 0)
    )
}

/**
 * ViewModel for the Analytics screen, computing real metrics from [TaskRepository]
 * and [GoalRepository].
 */
class AnalyticsViewModel(
    private val taskRepository: TaskRepository,
    private val goalRepository: GoalRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AnalyticsUiState(isLoading = true))
    val uiState: StateFlow<AnalyticsUiState> = _uiState.asStateFlow()

    init {
        observeTasks()
        observeGoals()
    }

    private fun observeTasks() {
        viewModelScope.launch {
            taskRepository.getTasks().collect { resource ->
                when (resource) {
                    is Resource.Loading -> {
                        _uiState.update { state ->
                            state.copy(isLoading = !state.hasAnyTasks, errorMessage = null)
                        }
                    }
                    is Resource.Success -> {
                        val computed = withContext(Dispatchers.Default) {
                            computeTaskAnalytics(resource.data)
                        }
                        _uiState.update { state ->
                            state.copy(
                                isLoading = false,
                                errorMessage = null,
                                totalTasks = computed.totalTasks,
                                totalCompletedTasks = computed.totalCompletedTasks,
                                completedThisWeek = computed.completedThisWeek,
                                completionRatePercent = computed.completionRatePercent,
                                bestDay = computed.bestDay,
                                weeklyActivity = computed.weeklyActivity,
                                categoryBreakdown = computed.categoryBreakdown,
                                hasAnyTasks = resource.data.isNotEmpty()
                            )
                        }
                    }
                    is Resource.Error -> {
                        _uiState.update { state ->
                            state.copy(
                                isLoading = false,
                                errorMessage = resource.message
                            )
                        }
                    }
                }
            }
        }
    }

    private fun observeGoals() {
        viewModelScope.launch {
            goalRepository.getGoals().collect { resource ->
                if (resource is Resource.Success) {
                    _uiState.update { it.copy(goals = resource.data) }
                }
            }
        }
    }

    fun refresh() {
        viewModelScope.launch {
            taskRepository.refreshTasks()
            goalRepository.refreshGoals()
        }
    }

    private data class ComputedTaskAnalytics(
        val totalTasks: Int,
        val totalCompletedTasks: Int,
        val completedThisWeek: Int,
        val completionRatePercent: Int,
        val bestDay: BestDaySummary?,
        val weeklyActivity: List<DailyCategoryCounts>,
        val categoryBreakdown: List<CategoryBreakdownItem>
    )

    private fun computeTaskAnalytics(tasks: List<Task>): ComputedTaskAnalytics {
        val zone = ZoneId.systemDefault()
        val today = LocalDate.now(zone)
        val weekStart = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        val weekEnd = weekStart.plusDays(6)

        val totalTasks = tasks.size
        val completedTasks = tasks.filter { it.isCompleted }
        val totalCompleted = completedTasks.size
        val completionRate = if (totalTasks > 0) {
            ((totalCompleted.toFloat() / totalTasks.toFloat()) * 100f).toInt()
        } else {
            0
        }

        // Accumulate Mon..Sun counts for the current week
        val dayBuckets = DayOfWeek.entries.associateWith { intArrayOf(0, 0, 0, 0) } // work, personal, learning, other

        for (task in completedTasks) {
            val timestamp = task.completedAt ?: task.dueDate ?: task.createdAt
            if (timestamp <= 0L) continue
            val taskDate = Instant.ofEpochMilli(timestamp).atZone(zone).toLocalDate()
            if (!taskDate.isBefore(weekStart) && !taskDate.isAfter(weekEnd)) {
                val bucket = dayBuckets[taskDate.dayOfWeek] ?: continue
                when (normalizeCategory(task.category)) {
                    "work" -> bucket[0]++
                    "personal" -> bucket[1]++
                    "learning" -> bucket[2]++
                    else -> bucket[3]++
                }
            }
        }

        val weeklyActivity = DayOfWeek.entries.map { day ->
            val counts = dayBuckets[day] ?: intArrayOf(0, 0, 0, 0)
            DailyCategoryCounts(
                dayOfWeek = day,
                label = day.getDisplayName(TextStyle.SHORT, Locale.getDefault()),
                work = counts[0],
                personal = counts[1],
                learning = counts[2],
                other = counts[3]
            )
        }

        val completedThisWeek = weeklyActivity.sumOf { it.total }
        val bestDayEntry = weeklyActivity.filter { it.total > 0 }.maxByOrNull { it.total }
        val bestDay = bestDayEntry?.let { BestDaySummary(it.label, it.total) }

        // All-time completed-task distribution by category
        var workCount = 0
        var personalCount = 0
        var learningCount = 0
        var otherCount = 0

        for (task in completedTasks) {
            when (normalizeCategory(task.category)) {
                "work" -> workCount++
                "personal" -> personalCount++
                "learning" -> learningCount++
                else -> otherCount++
            }
        }

        fun percentOf(count: Int): Int =
            if (totalCompleted > 0) ((count.toFloat() / totalCompleted.toFloat()) * 100f).toInt() else 0

        val breakdown = buildList {
            add(CategoryBreakdownItem("work", "Work", workCount, percentOf(workCount)))
            add(CategoryBreakdownItem("personal", "Personal", personalCount, percentOf(personalCount)))
            add(CategoryBreakdownItem("learning", "Learning", learningCount, percentOf(learningCount)))
            if (otherCount > 0) {
                add(CategoryBreakdownItem("other", "Other", otherCount, percentOf(otherCount)))
            }
        }

        return ComputedTaskAnalytics(
            totalTasks = totalTasks,
            totalCompletedTasks = totalCompleted,
            completedThisWeek = completedThisWeek,
            completionRatePercent = completionRate,
            bestDay = bestDay,
            weeklyActivity = weeklyActivity,
            categoryBreakdown = breakdown
        )
    }

    private fun normalizeCategory(raw: String): String {
        return when (raw.trim().lowercase()) {
            "work" -> "work"
            "personal" -> "personal"
            "learning" -> "learning"
            else -> "other"
        }
    }
}

class AnalyticsViewModelFactory(
    private val taskRepository: TaskRepository,
    private val goalRepository: GoalRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return AnalyticsViewModel(taskRepository, goalRepository) as T
    }
}
