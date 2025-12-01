package com.yummy.fivegame

import androidx.lifecycle.ViewModel
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue

class GameViewModel : ViewModel() {
    companion object {
        const val BOARD_SIZE = 15
    }

    enum class Player { BLACK, WHITE }
    enum class CellState { EMPTY, BLACK, WHITE }
    enum class GameResult { ONGOING, BLACK_WIN, WHITE_WIN, DRAW }
    enum class UndoRequestState { NONE, PENDING_BLACK, PENDING_WHITE }

    var board by mutableStateOf(Array(BOARD_SIZE) { Array(BOARD_SIZE) { CellState.EMPTY } })
        private set
    var currentPlayer by mutableStateOf(Player.BLACK)
        private set
    var gameResult by mutableStateOf(GameResult.ONGOING)
        private set
    var undoRequestState by mutableStateOf(UndoRequestState.NONE)
        private set
    
    // 棋步历史记录
    private val moveHistory = mutableListOf<Pair<Int, Int>>()

    fun play(x: Int, y: Int): Boolean {
        if (board[x][y] != CellState.EMPTY || gameResult != GameResult.ONGOING) return false
        
        // 记录棋步
        moveHistory.add(x to y)
        
        board = board.copyOf().apply {
            this[x] = this[x].copyOf()
            this[x][y] = if (currentPlayer == Player.BLACK) CellState.BLACK else CellState.WHITE
        }
        if (checkWin(x, y)) {
            gameResult = if (currentPlayer == Player.BLACK) GameResult.BLACK_WIN else GameResult.WHITE_WIN
        } else if (board.all { row -> row.all { it != CellState.EMPTY } }) {
            gameResult = GameResult.DRAW
        } else {
            currentPlayer = if (currentPlayer == Player.BLACK) Player.WHITE else Player.BLACK
        }
        return true
    }

    fun reset() {
        board = Array(BOARD_SIZE) { Array(BOARD_SIZE) { CellState.EMPTY } }
        currentPlayer = Player.BLACK
        gameResult = GameResult.ONGOING
        undoRequestState = UndoRequestState.NONE
        moveHistory.clear()
    }
    
    // 请求悔棋
    fun requestUndo() {
        if (gameResult != GameResult.ONGOING || moveHistory.isEmpty()) return
        
        undoRequestState = when (currentPlayer) {
            Player.BLACK -> UndoRequestState.PENDING_WHITE
            Player.WHITE -> UndoRequestState.PENDING_BLACK
        }
    }
    
    // 同意悔棋
    fun acceptUndo() {
        if (undoRequestState == UndoRequestState.NONE || moveHistory.isEmpty()) return
        
        // 撤销最后一步
        val lastMove = moveHistory.removeAt(moveHistory.size - 1)
        board = board.copyOf().apply {
            this[lastMove.first] = this[lastMove.first].copyOf()
            this[lastMove.first][lastMove.second] = CellState.EMPTY
        }
        
        // 切换当前玩家
        currentPlayer = if (currentPlayer == Player.BLACK) Player.WHITE else Player.BLACK
        
        // 清除悔棋请求状态
        undoRequestState = UndoRequestState.NONE
    }
    
    // 拒绝悔棋
    fun rejectUndo() {
        undoRequestState = UndoRequestState.NONE
    }
    
    // 检查是否可以悔棋
    fun canUndo(): Boolean {
        return gameResult == GameResult.ONGOING && moveHistory.isNotEmpty()
    }
    
    // 检查是否有待处理的悔棋请求
    fun hasPendingUndoRequest(): Boolean {
        return undoRequestState != UndoRequestState.NONE
    }
    
    // 获取悔棋请求的玩家
    fun getUndoRequestPlayer(): Player? {
        return when (undoRequestState) {
            UndoRequestState.PENDING_BLACK -> Player.BLACK
            UndoRequestState.PENDING_WHITE -> Player.WHITE
            UndoRequestState.NONE -> null
        }
    }
    
    // 认输功能
    fun surrender() {
        if (gameResult != GameResult.ONGOING) return
        
        // 当前玩家认输，对方获胜
        gameResult = when (currentPlayer) {
            Player.BLACK -> GameResult.WHITE_WIN
            Player.WHITE -> GameResult.BLACK_WIN
        }
        
        // 清除悔棋请求状态
        undoRequestState = UndoRequestState.NONE
    }
    
    // 检查是否可以认输
    fun canSurrender(): Boolean {
        return gameResult == GameResult.ONGOING && moveHistory.isNotEmpty()
    }

    private fun checkWin(x: Int, y: Int): Boolean {
        val target = board[x][y]
        fun count(dx: Int, dy: Int): Int {
            var cnt = 0
            var nx = x + dx
            var ny = y + dy
            while (nx in 0 until BOARD_SIZE && ny in 0 until BOARD_SIZE && board[nx][ny] == target) {
                cnt++
                nx += dx
                ny += dy
            }
            return cnt
        }
        val directions = listOf(
            1 to 0, 0 to 1, 1 to 1, 1 to -1
        )
        return directions.any { (dx, dy) ->
            1 + count(dx, dy) + count(-dx, -dy) >= 5
        }
    }
} 