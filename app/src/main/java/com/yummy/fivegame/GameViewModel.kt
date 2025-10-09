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

    var board by mutableStateOf(Array(BOARD_SIZE) { Array(BOARD_SIZE) { CellState.EMPTY } })
        private set
    var currentPlayer by mutableStateOf(Player.BLACK)
        private set
    var gameResult by mutableStateOf(GameResult.ONGOING)
        private set

    fun play(x: Int, y: Int) {
        if (board[x][y] != CellState.EMPTY || gameResult != GameResult.ONGOING) return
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
    }

    fun reset() {
        board = Array(BOARD_SIZE) { Array(BOARD_SIZE) { CellState.EMPTY } }
        currentPlayer = Player.BLACK
        gameResult = GameResult.ONGOING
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