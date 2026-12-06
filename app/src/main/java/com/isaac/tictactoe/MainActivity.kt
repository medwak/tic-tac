package com.isaac.tictactoe

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val BgColor = Color(0xFF0F172A)
private val CellColor = Color(0xFF1E293B)
private val WinColor = Color(0xFF166534)
private val XColor = Color(0xFF38BDF8)
private val OColor = Color(0xFFFB7185)
private val MutedColor = Color(0xFF94A3B8)

private val WIN_LINES = listOf(
    listOf(0, 1, 2), listOf(3, 4, 5), listOf(6, 7, 8),
    listOf(0, 3, 6), listOf(1, 4, 7), listOf(2, 5, 8),
    listOf(0, 4, 8), listOf(2, 4, 6)
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
                GameScreen()
            }
        }
    }
}

enum class Difficulty(val label: String) { EASY("Easy"), HARD("Unbeatable") }

private fun winningLine(board: List<String>): List<Int>? =
    WIN_LINES.firstOrNull { (a, b, c) ->
        board[a].isNotEmpty() && board[a] == board[b] && board[b] == board[c]
    }

private fun isFull(board: List<String>) = board.none { it.isEmpty() }

private fun minimax(board: MutableList<String>, isCpuTurn: Boolean, depth: Int): Int {
    winningLine(board)?.let { line ->
        return if (board[line[0]] == "O") 10 - depth else depth - 10
    }
    if (isFull(board)) return 0

    var best = if (isCpuTurn) Int.MIN_VALUE else Int.MAX_VALUE
    for (i in board.indices) {
        if (board[i].isEmpty()) {
            board[i] = if (isCpuTurn) "O" else "X"
            val score = minimax(board, !isCpuTurn, depth + 1)
            board[i] = ""
            best = if (isCpuTurn) maxOf(best, score) else minOf(best, score)
        }
    }
    return best
}

private fun bestMove(board: List<String>): Int {
    val work = board.toMutableList()
    var bestScore = Int.MIN_VALUE
    var move = -1
    for (i in work.indices) {
        if (work[i].isEmpty()) {
            work[i] = "O"
            val score = minimax(work, false, 1)
            work[i] = ""
            if (score > bestScore) {
                bestScore = score
                move = i
            }
        }
    }
    return move
}

private fun randomMove(board: List<String>): Int =
    board.indices.filter { board[it].isEmpty() }.random()

@Composable
fun GameScreen() {
    var board by rememberSaveable { mutableStateOf(List(9) { "" }) }
    var xTurn by rememberSaveable { mutableStateOf(true) }
    var vsComputer by rememberSaveable { mutableStateOf(true) }
    var difficultyName by rememberSaveable { mutableStateOf(Difficulty.HARD.name) }
    var xScore by rememberSaveable { mutableStateOf(0) }
    var oScore by rememberSaveable { mutableStateOf(0) }
    var draws by rememberSaveable { mutableStateOf(0) }
    var scored by rememberSaveable { mutableStateOf(false) }

    val difficulty = Difficulty.valueOf(difficultyName)
    val winLine = winningLine(board)
    val winner = winLine?.let { board[it[0]] }
    val draw = winner == null && isFull(board)
    val gameOver = winner != null || draw

    fun resetBoard() {
        board = List(9) { "" }
        xTurn = true
        scored = false
    }

    fun place(index: Int) {
        if (board[index].isNotEmpty() || gameOver) return
        board = board.toMutableList().also { it[index] = if (xTurn) "X" else "O" }
        xTurn = !xTurn
    }

    if (gameOver && !scored) {
        when {
            winner == "X" -> xScore++
            winner == "O" -> oScore++
            else -> draws++
        }
        scored = true
    }

    androidx.compose.runtime.LaunchedEffect(board, vsComputer, difficultyName) {
        if (vsComputer && !xTurn && !gameOver) {
            kotlinx.coroutines.delay(450)
            val move = if (difficulty == Difficulty.HARD) bestMove(board) else randomMove(board)
            if (move >= 0) place(move)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BgColor)
            .statusBarsPadding()
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Tic Tac Toe", color = Color.White, fontSize = 32.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(12.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = vsComputer,
                onClick = { vsComputer = true; resetBoard() },
                label = { Text("vs Computer") }
            )
            FilterChip(
                selected = !vsComputer,
                onClick = { vsComputer = false; resetBoard() },
                label = { Text("2 Players") }
            )
        }

        if (vsComputer) {
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Difficulty.values().forEach { d ->
                    FilterChip(
                        selected = difficulty == d,
                        onClick = { difficultyName = d.name; resetBoard() },
                        label = { Text(d.label) }
                    )
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
            ScoreBox(if (vsComputer) "You (X)" else "Player X", xScore, XColor)
            ScoreBox("Draws", draws, MutedColor)
            ScoreBox(if (vsComputer) "CPU (O)" else "Player O", oScore, OColor)
        }

        Spacer(Modifier.height(20.dp))

        val status = when {
            winner != null -> if (vsComputer) {
                if (winner == "X") "You win! 🎉" else "Computer wins"
            } else "Player $winner wins! 🎉"
            draw -> "It's a draw"
            vsComputer && !xTurn -> "Computer is thinking…"
            else -> if (xTurn) "X's turn" else "O's turn"
        }
        Text(status, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Medium)

        Spacer(Modifier.height(16.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            for (row in 0 until 3) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    for (col in 0 until 3) {
                        val index = row * 3 + col
                        Cell(
                            value = board[index],
                            highlighted = winLine?.contains(index) == true,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxSize(),
                            onClick = {
                                if (!(vsComputer && !xTurn)) place(index)
                            }
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(24.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(
                onClick = { resetBoard() },
                colors = ButtonDefaults.buttonColors(containerColor = XColor, contentColor = BgColor)
            ) { Text("New Game") }
            OutlinedButton(onClick = { xScore = 0; oScore = 0; draws = 0; resetBoard() }) {
                Text("Reset Scores", color = Color.White)
            }
        }
    }
}

@Composable
private fun ScoreBox(label: String, value: Int, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, color = MutedColor, fontSize = 13.sp, textAlign = TextAlign.Center)
        Text(value.toString(), color = color, fontSize = 26.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun Cell(value: String, highlighted: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val bg by animateColorAsState(if (highlighted) WinColor else CellColor, label = "cellBg")
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(bg)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = value,
            color = if (value == "X") XColor else OColor,
            fontSize = 56.sp,
            fontWeight = FontWeight.ExtraBold
        )
    }
}
