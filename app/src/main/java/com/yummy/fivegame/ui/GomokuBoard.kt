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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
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
                    .background(Color(0xFFFAF8EF))
            ) {
                Canvas(modifier = Modifier.matchParentSize()) {
                    val cellSize = size.width / (boardSize - 1)
                    val margin = cellSize / 2
                    
                    // 画网格线
                    for (i in 0 until boardSize) {
                        val x = margin + i * cellSize
                        val y = margin + i * cellSize
                        
                        // 垂直线
                        drawLine(
                            color = Color.Black,
                            start = androidx.compose.ui.geometry.Offset(x, margin),
                            end = androidx.compose.ui.geometry.Offset(x, size.height - margin),
                            strokeWidth = 1.5f
                        )
                        
                        // 水平线
                        drawLine(
                            color = Color.Black,
                            start = androidx.compose.ui.geometry.Offset(margin, y),
                            end = androidx.compose.ui.geometry.Offset(size.width - margin, y),
                            strokeWidth = 1.5f
                        )
                    }
                    
                    // 画天元点（中心点）
                    val centerX = margin + (boardSize - 1) / 2 * cellSize
                    val centerY = margin + (boardSize - 1) / 2 * cellSize
                    drawCircle(
                        color = Color.Black,
                        radius = 10f,
                        center = androidx.compose.ui.geometry.Offset(centerX, centerY)
                    )
                    
                    // 画四个角点
                    val cornerRadius = 2f
                    drawCircle(Color.Black, radius = cornerRadius, center = androidx.compose.ui.geometry.Offset(margin + 3 * cellSize, margin + 3 * cellSize))
                    drawCircle(Color.Black, radius = cornerRadius, center = androidx.compose.ui.geometry.Offset(margin + 11 * cellSize, margin + 3 * cellSize))
                    drawCircle(Color.Black, radius = cornerRadius, center = androidx.compose.ui.geometry.Offset(margin + 3 * cellSize, margin + 11 * cellSize))
                    drawCircle(Color.Black, radius = cornerRadius, center = androidx.compose.ui.geometry.Offset(margin + 11 * cellSize, margin + 11 * cellSize))
                    
                    // 画棋子
                    for (x in 0 until boardSize) {
                        for (y in 0 until boardSize) {
                            val cx = margin + x * cellSize
                            val cy = margin + y * cellSize
                            when (board[x][y]) {
                                CellState.BLACK -> {
                                    // 黑子带阴影效果
                                    drawCircle(
                                        color = Color(0xFF333333),
                                        radius = cellSize * 0.4f,
                                        center = androidx.compose.ui.geometry.Offset(cx + 1f, cy + 1f)
                                    )
                                    drawCircle(
                                        color = Color.Black,
                                        radius = cellSize * 0.4f,
                                        center = androidx.compose.ui.geometry.Offset(cx, cy)
                                    )
                                }
                                CellState.WHITE -> {
                                    // 白子带边框
                                    drawCircle(
                                        color = Color.Black,
                                        radius = cellSize * 0.4f + 1f,
                                        center = androidx.compose.ui.geometry.Offset(cx, cy)
                                    )
                                    drawCircle(
                                        color = Color.White,
                                        radius = cellSize * 0.4f,
                                        center = androidx.compose.ui.geometry.Offset(cx, cy)
                                    )
                                }
                                else -> {}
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
                            viewModel.play(x, y)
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