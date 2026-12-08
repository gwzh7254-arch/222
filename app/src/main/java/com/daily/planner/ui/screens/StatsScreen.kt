package com.daily.planner.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.daily.planner.ui.theme.DesignTokens
import com.daily.planner.viewmodel.PlannerViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

enum class TimeTab(val label: String) { DAY("日"), WEEK("周"), MONTH("月"), YEAR("年") }

@Composable
fun StatsScreen(viewModel: PlannerViewModel, bottomPadding: PaddingValues) {
    var selectedTab by remember { mutableStateOf(TimeTab.WEEK) }
    val records = viewModel.focusRecords
    val nowMs = System.currentTimeMillis()
    val cal = Calendar.getInstance()

    val filteredRecords = remember(selectedTab, records.size) {
        records.filter { rec ->
            val diffDays = (nowMs - rec.timestamp) / 86400000L
            when (selectedTab) { TimeTab.DAY -> diffDays == 0L; TimeTab.WEEK -> diffDays < 7L; TimeTab.MONTH -> diffDays < 30L; TimeTab.YEAR -> diffDays < 365L }
        }
    }
    val totalMins = filteredRecords.sumOf { it.durationMinutes }
    val totalSessions = filteredRecords.size

    val chartData = remember(selectedTab, records.size) {
        val data = mutableListOf<Pair<String, Int>>()
        val format = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val displayFormat = SimpleDateFormat("M/d", Locale.getDefault())
        val daysCount = when(selectedTab) { TimeTab.DAY -> 1; TimeTab.WEEK -> 7; TimeTab.MONTH -> 30; TimeTab.YEAR -> 12 }
        
        if (selectedTab == TimeTab.YEAR) {
            for (i in 11 downTo 0) {
                cal.timeInMillis = nowMs; cal.add(Calendar.MONTH, -i)
                val mStr = SimpleDateFormat("yyyy-MM", Locale.getDefault()).format(cal.time)
                data.add(SimpleDateFormat("M月", Locale.getDefault()).format(cal.time) to records.filter { format.format(Date(it.timestamp)).startsWith(mStr) }.sumOf { it.durationMinutes })
            }
        } else {
            val step = if(selectedTab == TimeTab.MONTH) 3 else 1
            for (i in (daysCount-1) downTo 0 step step) {
                cal.timeInMillis = nowMs; cal.add(Calendar.DAY_OF_YEAR, -i)
                val key = format.format(cal.time)
                data.add(displayFormat.format(cal.time) to records.filter { it.dateKey == key }.sumOf { it.durationMinutes })
            }
        }
        data
    }

    Column(modifier = Modifier.fillMaxSize().background(DesignTokens.ColorBackground).statusBarsPadding().verticalScroll(rememberScrollState()).padding(20.dp, 12.dp, 20.dp, bottomPadding.calculateBottomPadding() + 24.dp)) {
        Text("数据统计", fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = DesignTokens.ColorTextPrimary)
        Spacer(modifier = Modifier.height(16.dp))

        Row(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp)).background(DesignTokens.iOSLightGray).padding(2.dp)) {
            TimeTab.entries.forEach { tab ->
                val isSelected = selectedTab == tab
                Box(modifier = Modifier.weight(1f).clip(RoundedCornerShape(6.dp)).background(if (isSelected) DesignTokens.ColorSurface else Color.Transparent).clickable { selectedTab = tab }.padding(vertical = 6.dp), contentAlignment = Alignment.Center) {
                    Text(tab.label, fontSize = 13.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium, color = DesignTokens.ColorTextPrimary)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            StatCard("专注时长", String.format(Locale.US, "%.1fh", totalMins / 60f), DesignTokens.iOSBlue, Modifier.weight(1f))
            StatCard("专注次数", "$totalSessions 次", DesignTokens.iOSOrange, Modifier.weight(1f))
        }

        Spacer(modifier = Modifier.height(16.dp))
        Column(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(DesignTokens.RadiusCard)).background(DesignTokens.ColorSurface).padding(16.dp)) {
            Text("专注趋势", fontSize = 15.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(16.dp))
            Canvas(modifier = Modifier.fillMaxWidth().height(150.dp)) {
                val maxMins = (chartData.maxOfOrNull { it.second } ?: 60).coerceAtLeast(10)
                val stepX = size.width / (chartData.size.coerceAtLeast(2) - 1)
                val path = Path()
                chartData.forEachIndexed { i, data ->
                    val x = i * stepX
                    val y = size.height - (data.second.toFloat() / maxMins * size.height)
                    if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                }
                drawPath(path, color = DesignTokens.iOSBlue, style = Stroke(width = 3.dp.toPx()))
                chartData.forEachIndexed { i, data ->
                    val x = i * stepX
                    val y = size.height - (data.second.toFloat() / maxMins * size.height)
                    drawCircle(color = DesignTokens.ColorSurface, radius = 6.dp.toPx(), center = Offset(x, y))
                    drawCircle(color = DesignTokens.iOSBlue, radius = 4.dp.toPx(), center = Offset(x, y))
                }
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        Column(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(DesignTokens.RadiusCard)).background(DesignTokens.ColorSurface).padding(16.dp)) {
            Text("全年学习热力图 (近 60 天)", fontSize = 15.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(12.dp))
            
            val heatmapData = remember(records.size) {
                val map = mutableMapOf<String, Int>()
                val f = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                for (i in 0..60) {
                    cal.timeInMillis = nowMs; cal.add(Calendar.DAY_OF_YEAR, -i)
                    val k = f.format(cal.time)
                    map[k] = records.filter { it.dateKey == k }.sumOf { it.durationMinutes }
                }
                map
            }

            Canvas(modifier = Modifier.fillMaxWidth().height(120.dp)) {
                val columns = 12
                val rows = 5
                val cellSize = size.height / rows
                val padding = 3.dp.toPx()
                for (c in 0 until columns) {
                    for (r in 0 until rows) {
                        val dayOffset = (columns - 1 - c) * rows + (rows - 1 - r)
                        if (dayOffset > 60) continue
                        cal.timeInMillis = nowMs; cal.add(Calendar.DAY_OF_YEAR, -dayOffset)
                        val mins = heatmapData[SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(cal.time)] ?: 0
                        val color = when {
                            mins >= 120 -> DesignTokens.iOSGreen
                            mins >= 60 -> DesignTokens.iOSGreen.copy(alpha = 0.6f)
                            mins > 0 -> DesignTokens.iOSGreen.copy(alpha = 0.3f)
                            else -> DesignTokens.ColorBackground
                        }
                        drawRoundRect(color = color, topLeft = Offset(c * cellSize + padding, r * cellSize + padding), size = Size(cellSize - padding*2, cellSize - padding*2), cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()))
                    }
                }
            }
        }
    }
}

@Composable
private fun StatCard(title: String, value: String, accent: Color, modifier: Modifier = Modifier) {
    Column(modifier = modifier.clip(RoundedCornerShape(DesignTokens.RadiusCard)).background(DesignTokens.ColorSurface).padding(16.dp)) {
        Text(title, fontSize = 13.sp, color = DesignTokens.ColorTextSecondary)
        Spacer(modifier = Modifier.height(6.dp))
        Text(value, fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = accent)
    }
}
