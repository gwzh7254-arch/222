package com.daily.planner.viewmodel

import android.app.Application
import androidx.compose.runtime.*
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.daily.planner.data.PlannerRepository
import com.daily.planner.model.*
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class PlannerViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = PlannerRepository(application.applicationContext)
    
    val todos = mutableStateListOf<TodoItem>()
    val focusRecords = mutableStateListOf<FocusRecord>()
    var selectedTab by mutableIntStateOf(0)

    var activeTaskId by mutableStateOf<String?>(null)
    var focusMode by mutableStateOf(FocusMode.POMODORO)
    var customPomodoroMinutes by mutableIntStateOf(25)
    var remainingSeconds by mutableIntStateOf(25 * 60)
    var elapsedSeconds by mutableIntStateOf(0)
    var isTimerRunning by mutableStateOf(false)
    var strictMode by mutableStateOf(false)
    var lastCompletedMessage by mutableStateOf<String?>(null)
    
    val totalEnergy: Int get() = focusRecords.sumOf { it.energyGenerated }

    private var timerJob: Job? = null

    init {
        todos.addAll(repository.loadTodos())
        focusRecords.addAll(repository.loadRecords())
        activeTaskId = todos.firstOrNull { !it.isCompleted }?.id
    }

    val activeTask: TodoItem? get() = todos.firstOrNull { it.id == activeTaskId }

    fun saveTodo(todo: TodoItem) {
        val idx = todos.indexOfFirst { it.id == todo.id }
        if (idx >= 0) todos[idx] = todo else todos.add(0, todo)
        repository.saveTodos(todos)
    }

    fun toggleTodoCompleted(id: String) {
        val idx = todos.indexOfFirst { it.id == id }
        if (idx >= 0) {
            val t = todos[idx]
            todos[idx] = t.copy(isCompleted = !t.isCompleted)
            if (todos[idx].isCompleted && t.repeatMode != RepeatMode.NONE) {
                todos.add(0, t.copy(id = java.util.UUID.randomUUID().toString(), isCompleted = false, completedPomodoros = 0, subTasks = t.subTasks.map { it.copy(isCompleted = false) }))
            }
            repository.saveTodos(todos)
        }
    }
    
    fun toggleSubTask(taskId: String, subTaskId: String) {
        val idx = todos.indexOfFirst { it.id == taskId }
        if (idx >= 0) {
            val t = todos[idx]
            val newSubs = t.subTasks.map { if (it.id == subTaskId) it.copy(isCompleted = !it.isCompleted) else it }
            todos[idx] = t.copy(subTasks = newSubs)
            repository.saveTodos(todos)
        }
    }

    fun deleteTodo(id: String) { todos.removeAll { it.id == id }; repository.saveTodos(todos) }

    fun startFocusForTask(task: TodoItem) {
        pauseTimer()
        activeTaskId = task.id
        focusMode = task.defaultFocusMode
        customPomodoroMinutes = task.durationMinutes
        remainingSeconds = task.durationMinutes * 60
        elapsedSeconds = 0
        selectedTab = 1 // 0=Todo, 1=Focus, 2=Garden, 3=Stats
    }

    fun startTimer() {
        if (isTimerRunning) return
        isTimerRunning = true
        timerJob = viewModelScope.launch {
            while (isTimerRunning) {
                delay(1000L)
                if (focusMode == FocusMode.COUNT_UP) {
                    elapsedSeconds += 1
                } else {
                    if (remainingSeconds > 0) { remainingSeconds -= 1; elapsedSeconds += 1 } 
                    else { completeSessionInternal(); break }
                }
            }
        }
    }

    fun pauseTimer() {
        isTimerRunning = false
        timerJob?.cancel()
    }

    fun resetTimer() {
        pauseTimer()
        elapsedSeconds = 0
        remainingSeconds = if(focusMode == FocusMode.COUNT_UP) 0 else customPomodoroMinutes * 60
    }

    fun finishEarly() { completeSessionInternal() }

    private fun completeSessionInternal() {
        pauseTimer()
        val mins = (elapsedSeconds / 60).coerceAtLeast(1)
        if (focusMode == FocusMode.POMODORO || focusMode == FocusMode.COUNT_UP) {
            val task = activeTask
            val energy = mins * 2 // 1 min = 2 energy
            focusRecords.add(0, FocusRecord(
                taskId = task?.id, taskTitle = task?.title ?: "自由专注", category = task?.category ?: TaskCategory.STUDY,
                durationMinutes = mins, dateKey = PlannerRepository.todayDateKey(), energyGenerated = energy
            ))
            repository.saveRecords(focusRecords)
            if (task != null) {
                val idx = todos.indexOfFirst { it.id == task.id }
                if (idx >= 0) {
                    todos[idx] = todos[idx].copy(completedPomodoros = todos[idx].completedPomodoros + 1)
                    repository.saveTodos(todos)
                }
            }
            lastCompletedMessage = "本次专注收获了 ${energy} 滴专注能量！可以在专注森林里种树啦！"
        }
        resetTimer()
    }
}
