package com.yummy.fivegame.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import android.media.MediaPlayer
import com.yummy.fivegame.R
import com.yummy.fivegame.GameViewModel
import com.yummy.fivegame.GameViewModel.CellState
import com.yummy.fivegame.GameViewModel.GameResult
import com.yummy.fivegame.GameViewModel.Player
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.ui.input.pointer.pointerInput

@Composable
fun GomokuBoard(viewModel: GameViewModel, modifier: Modifier = Modifier) {
    val board = viewModel.board
    val cellSize = 28.dp
    val boardSize = GameViewModel.BOARD_SIZE
    val boardPx = cellSize * boardSize

    // 认输确认对话框状态
    var showSurrenderDialog by remember { mutableStateOf(false) }

    // 落子声音
    val context = LocalContext.current
    val stonePlayer = remember {
        // 请在 res/raw 下放置 stone_place.mp3 并命名为 stone_place
        MediaPlayer.create(context, R.raw.stone_place)
    }
    DisposableEffect(Unit) {
        onDispose {
            stonePlayer.release()
        }
    }
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("当前玩家: ${if (viewModel.currentPlayer == Player.BLACK) "黑子" else "白子"}")
            Spacer(modifier = Modifier.height(8.dp))
            
            // 悔棋和认输按钮
            if (viewModel.canUndo() || viewModel.canSurrender()) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.padding(horizontal = 16.dp)
                ) {
                    if (viewModel.canUndo()) {
                        Button(onClick = { viewModel.requestUndo() }) {
                            Text("悔棋")
                        }
                    }
                    if (viewModel.canSurrender()) {
                        Button(
                            onClick = { showSurrenderDialog = true },
                            colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                                containerColor = androidx.compose.ui.graphics.Color(0xFFD32F2F)
                            )
                        ) {
                            Text("认输")
                        }
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            Box(
                modifier = Modifier
                    .size(boardPx)
                    // 背景色只做兜底，真正的木纹在 Canvas 里画
                    .background(Color(0xFFF5E6C8))
            ) {
                Canvas(modifier = Modifier.matchParentSize()) {
                    val cellSize = size.width / (boardSize - 1)
                    val margin = cellSize / 2

                    // ===== 棋盘木质背景 =====
                    // 柔和的木纹渐变（从浅到稍深的木色）
                    drawRect(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color(0xFFF7E4C5),
                                Color(0xFFE6C89C),
                                Color(0xFFF2DFC0)
                            ),
                            start = Offset.Zero,
                            end = Offset(size.width, size.height)
                        )
                    )

                    // 轻微横向木纹条纹（低透明度）
                    val stripeHeight = cellSize / 3f
                    for (i in 0..(size.height / stripeHeight).toInt()) {
                        val y = i * stripeHeight
                        drawRect(
                            color = Color(0x22D2AE7A),
                            topLeft = Offset(0f, y),
                            size = androidx.compose.ui.geometry.Size(size.width, stripeHeight / 4f)
                        )
                    }
                    
                    // ===== 画网格线（偏棕色，柔和一点）=====
                    for (i in 0 until boardSize) {
                        val x = margin + i * cellSize
                        val y = margin + i * cellSize
                        
                        // 垂直线
                        drawLine(
                            color = Color(0xFF6F4D2C),
                            start = androidx.compose.ui.geometry.Offset(x, margin),
                            end = androidx.compose.ui.geometry.Offset(x, size.height - margin),
                            strokeWidth = 1.2f
                        )
                        
                        // 水平线
                        drawLine(
                            color = Color(0xFF6F4D2C),
                            start = androidx.compose.ui.geometry.Offset(margin, y),
                            end = androidx.compose.ui.geometry.Offset(size.width - margin, y),
                            strokeWidth = 1.2f
                        )
                    }
                    
                    // ===== 画天元点（中心点）=====
                    val centerX = margin + (boardSize - 1) / 2 * cellSize
                    val centerY = margin + (boardSize - 1) / 2 * cellSize
                    drawCircle(
                        color = Color(0xFF4A3420),
                        radius = 6f,
                        center = androidx.compose.ui.geometry.Offset(centerX, centerY)
                    )
                    
                    // 画四个角点
                    val cornerRadius = 3f
                    val starColor = Color(0xFF4A3420)
                    drawCircle(starColor, radius = cornerRadius, center = androidx.compose.ui.geometry.Offset(margin + 3 * cellSize, margin + 3 * cellSize))
                    drawCircle(starColor, radius = cornerRadius, center = androidx.compose.ui.geometry.Offset(margin + 11 * cellSize, margin + 3 * cellSize))
                    drawCircle(starColor, radius = cornerRadius, center = androidx.compose.ui.geometry.Offset(margin + 3 * cellSize, margin + 11 * cellSize))
                    drawCircle(starColor, radius = cornerRadius, center = androidx.compose.ui.geometry.Offset(margin + 11 * cellSize, margin + 11 * cellSize))
                    
                    // 画棋子（偏真实、柔和的高光和阴影立体效果）
                    for (x in 0 until boardSize) {
                        for (y in 0 until boardSize) {
                            val cx = margin + x * cellSize
                            val cy = margin + y * cellSize
                            val center = Offset(cx, cy)
                            val radius = cellSize * 0.4f
                            val shadowOffset = Offset(2.2f, 2.2f)

                            when (board[x][y]) {
                                CellState.BLACK -> {
                                    // 棋子阴影（柔和、范围略大）
                                    drawCircle(
                                        color = Color(0x22000000),
                                        radius = radius * 1.1f,
                                        center = center + shadowOffset
                                    )

                                    // 黑子主体（从偏上方有高光的径向渐变）
                                    val highlightCenter = Offset(
                                        x = center.x - radius * 0.35f,
                                        y = center.y - radius * 0.35f
                                    )
                                    drawCircle(
                                        brush = Brush.radialGradient(
                                            colors = listOf(
                                                Color(0xFFCCCCCC), // 柔和高光
                                                Color(0xFF202020)  // 深灰而不是纯黑
                                            ),
                                            center = highlightCenter,
                                            radius = radius * 1.5f
                                        ),
                                        radius = radius,
                                        center = center
                                    )
                                }

                                CellState.WHITE -> {
                                    // 棋子阴影
                                    drawCircle(
                                        color = Color(0x1A000000),
                                        radius = radius * 1.06f,
                                        center = center + shadowOffset
                                    )

                                    // 白子外圈（淡灰色边框）
                                    drawCircle(
                                        color = Color(0xFFB0B0B0),
                                        radius = radius * 1.02f,
                                        center = center
                                    )

                                    // 白子主体（中心偏上的柔和高光）
                                    val highlightCenter = Offset(
                                        x = center.x - radius * 0.35f,
                                        y = center.y - radius * 0.35f
                                    )
                                    drawCircle(
                                        brush = Brush.radialGradient(
                                            colors = listOf(
                                                Color(0xFFFFFFFF),
                                                Color(0xFFDDDDDD)
                                            ),
                                            center = highlightCenter,
                                            radius = radius * 1.4f
                                        ),
                                        radius = radius * 0.98f,
                                        center = center
                                    )
                                }

                                else -> Unit
                            }
                        }
                    }
                }
                // 点击落子
                Box(modifier = Modifier
                    .matchParentSize()
                    .clickable { /* 空实现防止穿透 */ }
                    .pointerInput(boardSize) {
                        detectTapGestures { offset ->
                            val cellSize = size.width / (boardSize - 1)
                            val margin = cellSize / 2
                            
                            // 计算点击位置对应的棋盘坐标
                            val x = ((offset.x - margin) / cellSize + 0.5f).toInt().coerceIn(0, boardSize - 1)
                            val y = ((offset.y - margin) / cellSize + 0.5f).toInt().coerceIn(0, boardSize - 1)
                            if (viewModel.play(x, y)) {
                                // 播放落子声音，若正在播放则从头开始
                                try {
                                    if (stonePlayer.isPlaying) {
                                        stonePlayer.seekTo(0)
                                    }
                                    stonePlayer.start()
                                } catch (_: IllegalStateException) {
                                    // 防止在某些生命周期状态下崩溃
                                }
                            }
                        }
                    }
                )
            }
        }
        
        // 认输确认对话框
        if (showSurrenderDialog) {
            val currentPlayerName = if (viewModel.currentPlayer == Player.BLACK) "黑子" else "白子"
            AlertDialog(
                onDismissRequest = { showSurrenderDialog = false },
                title = { Text("确认认输") },
                text = { 
                    Text("${currentPlayerName}玩家，您确定要认输吗？") 
                },
                confirmButton = {
                    Button(
                        onClick = { 
                            viewModel.surrender()
                            showSurrenderDialog = false
                        },
                        colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                            containerColor = androidx.compose.ui.graphics.Color(0xFFD32F2F)
                        )
                    ) {
                        Text("确认认输")
                    }
                },
                dismissButton = {
                    Button(onClick = { showSurrenderDialog = false }) {
                        Text("取消")
                    }
                }
            )
        }
        
        // 悔棋确认对话框
        if (viewModel.hasPendingUndoRequest()) {
            val requestPlayer = viewModel.getUndoRequestPlayer()
            val currentPlayer = viewModel.currentPlayer
            val requestPlayerName = if (requestPlayer == Player.BLACK) "黑子" else "白子"
            val currentPlayerName = if (currentPlayer == Player.BLACK) "黑子" else "白子"
            
            AlertDialog(
                onDismissRequest = { viewModel.rejectUndo() },
                title = { Text("悔棋请求") },
                text = { 
                    Text("${requestPlayerName}玩家请求悔棋，${currentPlayerName}玩家是否同意？") 
                },
                confirmButton = {
                    Button(onClick = { viewModel.acceptUndo() }) {
                        Text("同意")
                    }
                },
                dismissButton = {
                    Button(onClick = { viewModel.rejectUndo() }) {
                        Text("拒绝")
                    }
                }
            )
        }
        
        // 胜负弹窗
        if (viewModel.gameResult != GameResult.ONGOING) {
            val msg = when (viewModel.gameResult) {
                GameResult.BLACK_WIN -> "黑子胜利！"
                GameResult.WHITE_WIN -> "白子胜利！"
                GameResult.DRAW -> "平局！"
                else -> ""
            }
            AlertDialog(
                onDismissRequest = {},
                title = { Text("游戏结束") },
                text = { Text(msg) },
                confirmButton = {
                    Button(onClick = { viewModel.reset() }) {
                        Text("再来一局")
                    }
                }
            )
        }
    }
} 