package com.daily.planner.ui.screens

import android.app.AppOpsManager
import android.content.Context
import android.content.Intent
import android.os.Process
import android.provider.Settings
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.daily.planner.model.FocusMode
import com.daily.planner.ui.theme.DesignTokens
import com.daily.planner.viewmodel.PlannerViewModel
import java.util.Locale

@Composable
fun FocusScreen(viewModel: PlannerViewModel, bottomPadding: PaddingValues) {
    val context = LocalContext.current
    var showPermissionDialog by remember { mutableStateOf(false) }

    fun checkUsageStatsPermission(): Boolean {
        val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
        val mode = appOps.checkOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS, Process.myUid(), context.packageName)
        return mode == AppOpsManager.MODE_ALLOWED
    }

    val displaySeconds = if (viewModel.focusMode == FocusMode.COUNT_UP) viewModel.elapsedSeconds else viewModel.remainingSeconds
    val mins = String.format(Locale.US, "%02d", displaySeconds / 60)
    val secs = String.format(Locale.US, "%02d", displaySeconds % 60)

    Column(modifier = Modifier.fillMaxSize().background(DesignTokens.ColorBackground).statusBarsPadding().verticalScroll(rememberScrollState()).padding(20.dp, 12.dp, 20.dp, bottomPadding.calculateBottomPadding() + 24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("沉浸模式", fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = DesignTokens.ColorTextPrimary)
            
            Box(modifier = Modifier.clip(CircleShape).background(if (viewModel.strictMode) DesignTokens.iOSOrange else DesignTokens.ColorSurface).clickable {
                    if (!viewModel.strictMode) { if (checkUsageStatsPermission()) viewModel.strictMode = true else showPermissionDialog = true } else { viewModel.strictMode = false }
                }.padding(12.dp, 7.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(if (viewModel.strictMode) Icons.Rounded.Lock else Icons.Rounded.LockOpen, null, tint = if (viewModel.strictMode) Color.White else DesignTokens.ColorTextSecondary, modifier = Modifier.size(15.dp))
                    Spacer(Modifier.width(5.dp))
                    Text(if (viewModel.strictMode) "学霸模式已开" else "学霸模式", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = if (viewModel.strictMode) Color.White else DesignTokens.ColorTextSecondary)
                }
            }
        }
        
        Spacer(Modifier.height(16.dp))
        Text(viewModel.activeTask?.title ?: "自由专注（未绑定任务）", fontSize = 15.sp, color = DesignTokens.ColorTextSecondary)

        Spacer(Modifier.height(50.dp))
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(Modifier.size(100.dp, 120.dp).clip(RoundedCornerShape(20.dp)).background(DesignTokens.ColorSurface), contentAlignment = Alignment.Center) {
                Text(mins, fontSize = 56.sp, fontWeight = FontWeight.ExtraBold, fontFamily = FontFamily.Monospace, color = DesignTokens.ColorTextPrimary)
            }
            Text(":", fontSize = 34.sp, fontWeight = FontWeight.Black, color = DesignTokens.ColorTextPrimary)
            Box(Modifier.size(100.dp, 120.dp).clip(RoundedCornerShape(20.dp)).background(DesignTokens.ColorSurface), contentAlignment = Alignment.Center) {
                Text(secs, fontSize = 56.sp, fontWeight = FontWeight.ExtraBold, fontFamily = FontFamily.Monospace, color = DesignTokens.ColorTextPrimary)
            }
        }
        
        Spacer(Modifier.height(16.dp))
        Text(if (viewModel.focusMode == FocusMode.COUNT_UP) "正向计时中..." else "番茄倒计时", fontSize = 14.sp, color = DesignTokens.ColorTextMuted)

        Spacer(Modifier.height(60.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(20.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { viewModel.resetTimer() }, modifier = Modifier.size(56.dp).clip(CircleShape).background(DesignTokens.ColorSurface)) {
                Icon(Icons.Rounded.Refresh, "重置", tint = DesignTokens.ColorTextSecondary, modifier = Modifier.size(28.dp))
            }
            Button(
                onClick = { if (viewModel.isTimerRunning) viewModel.pauseTimer() else viewModel.startTimer() },
                modifier = Modifier.height(64.dp).width(160.dp), shape = CircleShape, colors = ButtonDefaults.buttonColors(containerColor = DesignTokens.iOSBlue)
            ) {
                Icon(if (viewModel.isTimerRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, null, modifier = Modifier.size(28.dp))
                Spacer(Modifier.width(8.dp))
                Text(if (viewModel.isTimerRunning) "暂停" else "开始", fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
            IconButton(onClick = { viewModel.finishEarly() }, modifier = Modifier.size(56.dp).clip(CircleShape).background(DesignTokens.ColorSurface)) {
                Icon(Icons.Rounded.Check, "完成", tint = DesignTokens.iOSGreen, modifier = Modifier.size(28.dp))
            }
        }
    }

    if (showPermissionDialog) {
        AlertDialog(
            onDismissRequest = { showPermissionDialog = false }, title = { Text("需要系统授权") },
            text = { Text("学霸模式需要在「使用情况访问权限」中授权，以监控是否切出应用。") },
            confirmButton = { TextButton(onClick = { showPermissionDialog = false; context.startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)) }) { Text("去授权") } },
            dismissButton = { TextButton(onClick = { showPermissionDialog = false }) { Text("取消") } }
        )
    }
    
    viewModel.lastCompletedMessage?.let { msg ->
        AlertDialog(
            onDismissRequest = { viewModel.lastCompletedMessage = null }, title = { Text("专注达成 🎉") },
            text = { Text(msg) },
            confirmButton = { TextButton(onClick = { viewModel.lastCompletedMessage = null }) { Text("太棒了", color = DesignTokens.iOSBlue, fontWeight = FontWeight.Bold) } }
        )
    }
}
