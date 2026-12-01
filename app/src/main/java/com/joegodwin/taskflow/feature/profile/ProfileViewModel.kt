package com.joegodwin.taskflow.feature.profile

import android.content.Context
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import androidx.core.content.FileProvider
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.joegodwin.taskflow.core.common.Resource
import com.joegodwin.taskflow.domain.model.User
import com.joegodwin.taskflow.domain.repository.AuthRepository
import com.joegodwin.taskflow.domain.repository.GoalRepository
import com.joegodwin.taskflow.domain.repository.TaskRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class ProfileUiState(
    val user: User? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isGeneratingPdf: Boolean = false
)

class ProfileViewModel(
    private val authRepository: AuthRepository,
    private val taskRepository: TaskRepository,
    private val goalRepository: GoalRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(ProfileUiState(isLoading = true))
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init {
        loadUser()
    }

    private fun loadUser() {
        viewModelScope.launch {
            when (val result = authRepository.getCurrentUser()) {
                is Resource.Success -> {
                    _uiState.update { it.copy(user = result.data, isLoading = false) }
                }
                is Resource.Error -> {
                    _uiState.update { it.copy(errorMessage = result.message, isLoading = false) }
                }
                is Resource.Loading -> {
                    _uiState.update { it.copy(isLoading = true) }
                }
            }
        }
    }

    fun generateProgressReport(context: Context, onPdfGenerated: (Uri) -> Unit) {
        if (_uiState.value.isGeneratingPdf) return
        val appContext = context.applicationContext

        viewModelScope.launch {
            _uiState.update { it.copy(isGeneratingPdf = true, errorMessage = null) }

            try {
                // Wait for any in-flight loading state to settle before reading tasks & goals
                val tasksResource = withTimeoutOrNull(10_000L) {
                    taskRepository.getTasks().first { it !is Resource.Loading }
                }
                val goalsResource = withTimeoutOrNull(10_000L) {
                    goalRepository.getGoals().first { it !is Resource.Loading }
                }

                val tasks = (tasksResource as? Resource.Success)?.data ?: emptyList()
                val goals = (goalsResource as? Resource.Success)?.data ?: emptyList()

                val completedTasks = tasks.count { it.isCompleted }
                val pendingTasks = tasks.size - completedTasks
                val completionRate = if (tasks.isNotEmpty()) (completedTasks * 100 / tasks.size) else 0
                val userName = _uiState.value.user?.name ?: "Unknown"

                val uri = withContext(Dispatchers.IO) {
                    val pdfDocument = PdfDocument()
                    try {
                        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create() // A4 Size
                        val page = pdfDocument.startPage(pageInfo)
                        val canvas = page.canvas
                        val paint = Paint()

                        // Title
                        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                        paint.textSize = 24f
                        paint.color = android.graphics.Color.BLACK
                        canvas.drawText("TaskFlow Progress Report", 50f, 80f, paint)

                        // Date & User
                        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
                        paint.textSize = 14f
                        paint.color = android.graphics.Color.DKGRAY
                        val dateStr = SimpleDateFormat("MMMM dd, yyyy", Locale.getDefault()).format(Date())
                        canvas.drawText("Generated on: $dateStr", 50f, 110f, paint)
                        canvas.drawText("User: $userName", 50f, 130f, paint)

                        // Tasks Summary
                        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                        paint.textSize = 18f
                        paint.color = android.graphics.Color.BLACK
                        canvas.drawText("Tasks Overview", 50f, 180f, paint)

                        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
                        paint.textSize = 14f
                        canvas.drawText("Total Tasks: ${tasks.size}", 50f, 210f, paint)
                        canvas.drawText("Completed: $completedTasks", 50f, 235f, paint)
                        canvas.drawText("Pending: $pendingTasks", 50f, 260f, paint)
                        canvas.drawText("Completion Rate: $completionRate%", 50f, 285f, paint)

                        // Goals Summary
                        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                        paint.textSize = 18f
                        canvas.drawText("Active Goals", 50f, 335f, paint)

                        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
                        paint.textSize = 14f
                        var yPosition = 365f
                        if (goals.isEmpty()) {
                            canvas.drawText("No active goals.", 50f, yPosition, paint)
                        } else {
                            goals.take(10).forEach { goal ->
                                canvas.drawText("- ${goal.title}: ${goal.current} / ${goal.target} ${goal.unit}", 50f, yPosition, paint)
                                yPosition += 25f
                            }
                        }

                        // Branding Footer
                        paint.color = android.graphics.Color.GRAY
                        paint.textSize = 12f
                        canvas.drawText("Generated by TaskFlow App", 50f, 800f, paint)

                        pdfDocument.finishPage(page)

                        // Save to cache
                        val file = File(appContext.cacheDir, "TaskFlow_Report.pdf")
                        FileOutputStream(file).use { outputStream ->
                            pdfDocument.writeTo(outputStream)
                        }

                        FileProvider.getUriForFile(appContext, "${appContext.packageName}.fileprovider", file)
                    } finally {
                        pdfDocument.close()
                    }
                }

                _uiState.update { it.copy(isGeneratingPdf = false) }
                onPdfGenerated(uri)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { it.copy(isGeneratingPdf = false, errorMessage = "Failed to generate report") }
            }
        }
    }
}

class ProfileViewModelFactory(
    private val authRepository: AuthRepository,
    private val taskRepository: TaskRepository,
    private val goalRepository: GoalRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return ProfileViewModel(authRepository, taskRepository, goalRepository) as T
    }
}
