package com.daily.planner.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.daily.planner.ui.theme.DesignTokens
import com.daily.planner.viewmodel.PlannerViewModel

@Composable
fun GardenScreen(viewModel: PlannerViewModel, bottomPadding: PaddingValues) {
    val totalEnergy = viewModel.totalEnergy
    // 1 Tree = 100 energy (approx 50 mins of focus)
    val treesCount = (totalEnergy / 100).coerceAtMost(30)
    
    Column(modifier = Modifier.fillMaxSize().background(DesignTokens.ColorBackground).statusBarsPadding().padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = bottomPadding.calculateBottomPadding() + 24.dp)) {
        Text("专注花园 (Zen Garden)", fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = DesignTokens.ColorTextPrimary)
        Spacer(modifier = Modifier.height(8.dp))
        Text("你的每一次专注，都在这里化作一片森林。", fontSize = 14.sp, color = DesignTokens.ColorTextSecondary)
        
        Spacer(modifier = Modifier.height(24.dp))
        
        Row(modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(DesignTokens.RadiusCard)).background(DesignTokens.ColorSurface).padding(20.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column {
                Text("累计收集能量", fontSize = 13.sp, color = DesignTokens.ColorTextSecondary)
                Text("💧 $totalEnergy", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = DesignTokens.iOSBlue)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("已养成植物", fontSize = 13.sp, color = DesignTokens.ColorTextSecondary)
                Text("🌲 $treesCount 棵", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = DesignTokens.iOSGreen)
            }
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        
        // Render the Forest using Canvas
        Box(modifier = Modifier.fillMaxWidth().weight(1f).clip(RoundedCornerShape(DesignTokens.RadiusCard)).background(Color(0xFFE8F5E9)).padding(16.dp)) {
            if (treesCount == 0) {
                Text("暂无植物
快去专注获取能量吧！", fontSize = 15.sp, color = DesignTokens.ColorTextMuted, modifier = Modifier.align(Alignment.Center), textAlign = androidx.compose.ui.text.style.TextAlign.Center)
            } else {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cols = 5
                    val rows = 6
                    val cellWidth = size.width / cols
                    val cellHeight = size.height / rows
                    
                    var drawn = 0
                    for (r in 0 until rows) {
                        for (c in 0 until cols) {
                            if (drawn >= treesCount) break
                            val centerX = c * cellWidth + cellWidth / 2f
                            val bottomY = r * cellHeight + cellHeight - 10f
                            val scale = 1f + (r * 0.1f) // trees in back are slightly smaller
                            
                            // Draw Tree Trunk
                            drawRect(
                                color = Color(0xFF795548),
                                topLeft = Offset(centerX - 4f*scale, bottomY - 20f*scale),
                                size = Size(8f*scale, 20f*scale)
                            )
                            // Draw Canopy (Triangles)
                            val path1 = Path().apply {
                                moveTo(centerX, bottomY - 50f*scale)
                                lineTo(centerX - 22f*scale, bottomY - 10f*scale)
                                lineTo(centerX + 22f*scale, bottomY - 10f*scale)
                                close()
                            }
                            drawPath(path1, Color(0xFF2E7D32))
                            val path2 = Path().apply {
                                moveTo(centerX, bottomY - 65f*scale)
                                lineTo(centerX - 18f*scale, bottomY - 25f*scale)
                                lineTo(centerX + 18f*scale, bottomY - 25f*scale)
                                close()
                            }
                            drawPath(path2, Color(0xFF4CAF50))
                            
                            drawn++
                        }
                    }
                }
            }
        }
    }
}
