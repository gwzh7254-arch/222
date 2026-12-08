package com.daily.planner.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.daily.planner.model.TodoItem
import com.daily.planner.model.RepeatMode
import com.daily.planner.model.FocusMode
import com.daily.planner.ui.components.TaskEditorSheet
import com.daily.planner.ui.theme.DesignTokens
import com.daily.planner.viewmodel.PlannerViewModel

@Composable
fun TodoScreen(viewModel: PlannerViewModel, bottomPadding: PaddingValues) {
    var showCreateSheet by remember { mutableStateOf(false) }
    var editingTask by remember { mutableStateOf<TodoItem?>(null) }
    val allTodos = viewModel.todos

    Scaffold(
        containerColor = DesignTokens.ColorBackground,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showCreateSheet = true },
                containerColor = DesignTokens.iOSBlue,
                contentColor = Color.White,
                shape = CircleShape,
                modifier = Modifier.padding(bottom = bottomPadding.calculateBottomPadding() + 16.dp)
            ) { Icon(Icons.Rounded.Add, "新建任务") }
        }
    ) { innerPadding ->
        LazyColumn(
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 40.dp, bottom = bottomPadding.calculateBottomPadding() + 80.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item { Text("收件箱 (Inbox)", fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = DesignTokens.ColorTextPrimary) }
            item { Spacer(modifier = Modifier.height(10.dp)) }
            
            items(allTodos, key = { it.id }) { task ->
                TodoTaskCard(
                    task = task,
                    onToggleComplete = { viewModel.toggleTodoCompleted(task.id) },
                    onSubTaskToggle = { subId -> viewModel.toggleSubTask(task.id, subId) },
                    onStartFocus = { viewModel.startFocusForTask(task) },
                    onEdit = { editingTask = task },
                    onDelete = { viewModel.deleteTodo(task.id) }
                )
            }
        }
    }

    if (showCreateSheet) { TaskEditorSheet(onDismiss = { showCreateSheet = false }, onSave = { viewModel.saveTodo(it) }) }
    editingTask?.let { t -> TaskEditorSheet(initialTask = t, onDismiss = { editingTask = null }, onSave = { viewModel.saveTodo(it) }) }
}

@Composable
private fun TodoTaskCard(task: TodoItem, onToggleComplete: () -> Unit, onSubTaskToggle: (String) -> Unit, onStartFocus: () -> Unit, onEdit: () -> Unit, onDelete: () -> Unit) {
    Column(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(DesignTokens.RadiusCard)).background(DesignTokens.ColorSurface).padding(16.dp)) {
        Row(verticalAlignment = Alignment.Top) {
            IconButton(onClick = onToggleComplete, modifier = Modifier.size(32.dp)) {
                Icon(if (task.isCompleted) Icons.Rounded.CheckCircle else Icons.Outlined.CheckCircle, null, tint = if (task.isCompleted) DesignTokens.iOSGreen else DesignTokens.ColorTextMuted, modifier = Modifier.size(24.dp))
            }
            Spacer(modifier = Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(task.title, fontSize = 17.sp, fontWeight = FontWeight.SemiBold, color = if (task.isCompleted) DesignTokens.ColorTextMuted else DesignTokens.ColorTextPrimary, textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None)
                if (task.note.isNotBlank()) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(task.note, fontSize = 14.sp, color = DesignTokens.ColorTextSecondary)
                }
                
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    // Focus Mode Badge
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Timer, null, modifier = Modifier.size(14.dp), tint = DesignTokens.iOSOrange)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(task.defaultFocusMode.label, fontSize = 12.sp, color = DesignTokens.iOSOrange, fontWeight = FontWeight.Medium)
                    }
                    if (task.repeatMode != RepeatMode.NONE) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Repeat, null, modifier = Modifier.size(14.dp), tint = DesignTokens.iOSBlue)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(task.repeatMode.label, fontSize = 12.sp, color = DesignTokens.iOSBlue, fontWeight = FontWeight.Medium)
                        }
                    }
                }

                // SubTasks
                if (task.subTasks.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    task.subTasks.forEach { sub ->
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable { onSubTaskToggle(sub.id) }.padding(vertical = 4.dp)) {
                            Icon(if(sub.isCompleted) Icons.Rounded.CheckCircle else Icons.Outlined.CheckCircle, null, modifier = Modifier.size(16.dp), tint = if(sub.isCompleted) DesignTokens.iOSGreen else DesignTokens.ColorTextMuted)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(sub.title, fontSize = 14.sp, color = if(sub.isCompleted) DesignTokens.ColorTextMuted else DesignTokens.ColorTextPrimary, textDecoration = if (sub.isCompleted) TextDecoration.LineThrough else TextDecoration.None)
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Row {
                IconButton(onClick = onEdit, modifier = Modifier.size(34.dp)) { Icon(Icons.Outlined.Edit, "编辑", tint = DesignTokens.ColorTextSecondary, modifier = Modifier.size(18.dp)) }
                IconButton(onClick = onDelete, modifier = Modifier.size(34.dp)) { Icon(Icons.Outlined.DeleteOutline, "删除", tint = DesignTokens.iOSRed, modifier = Modifier.size(18.dp)) }
            }
            if (!task.isCompleted) {
                Box(modifier = Modifier.clip(RoundedCornerShape(8.dp)).background(DesignTokens.iOSBlue).clickable(onClick = onStartFocus).padding(horizontal = 16.dp, vertical = 8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.PlayArrow, null, tint = Color.White, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("去专注", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }
        }
    }
}
