package com.daily.planner.model

import androidx.compose.ui.graphics.Color
import java.util.UUID

enum class TaskCategory(val label: String, val colorHex: Long) {
    STUDY("文化课", 0xFF5856D6), // iOS Purple
    CODING("专业课", 0xFF007AFF), // iOS Blue
    ENGLISH("英语", 0xFF34C759),  // iOS Green
    EXAM("高考真题", 0xFFFF9500), // iOS Orange
    LIFE("日常", 0xFFFF2D55);     // iOS Pink

    val color: Color get() = Color(colorHex)
    companion object { fun fromName(name: String): TaskCategory = entries.firstOrNull { it.name == name } ?: STUDY }
}

enum class RepeatMode(val label: String) { NONE("不重复"), DAILY("每天"), WEEKDAYS("工作日"), WEEKLY("每周") }

enum class FocusMode(val label: String, val defaultMinutes: Int) {
    POMODORO("番茄倒计时", 25),
    COUNT_UP("正向计时", 0),
    SHORT_BREAK("短时休息", 5),
    LONG_BREAK("长时休息", 15)
}

data class SubTask(val id: String = UUID.randomUUID().toString(), val title: String, val isCompleted: Boolean = false)

data class TodoItem(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val note: String = "",
    val category: TaskCategory = TaskCategory.STUDY,
    val defaultFocusMode: FocusMode = FocusMode.POMODORO,
    val estimatedPomodoros: Int = 2,
    val completedPomodoros: Int = 0,
    val durationMinutes: Int = 25,
    val isCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val repeatMode: RepeatMode = RepeatMode.NONE,
    val subTasks: List<SubTask> = emptyList()
)

data class FocusRecord(
    val id: String = UUID.randomUUID().toString(),
    val taskId: String? = null,
    val taskTitle: String,
    val category: TaskCategory = TaskCategory.STUDY,
    val durationMinutes: Int,
    val timestamp: Long = System.currentTimeMillis(),
    val dateKey: String,
    val energyGenerated: Int = 0
)

enum class WhiteNoiseType(val label: String) { NONE("静音专注"), RAIN("夜雨滴答"), COTTAGE_FIRE("木屋炉火"), COSMOS("深空星际"), LIBRARY("自习室翻书") }
