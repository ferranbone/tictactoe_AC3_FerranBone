package com.example.tictactoe

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tictactoe.ui.theme.TictactoeTheme
import kotlinx.coroutines.delay
import kotlin.random.Random

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TictactoeTheme {
                MainApp()
            }
        }
    }
}

enum class Screen {
    MENU, TICTACTOE, BET
}

@Composable
fun MainApp() {
    var currentScreen by remember { mutableStateOf(Screen.MENU) }
    var score by remember { mutableStateOf(0) }
    var maxScore by remember { mutableStateOf(0) }

    when (currentScreen) {
        Screen.MENU -> MainMenuScreen(
            maxScore = maxScore,
            onPlay = {
                score = 0
                currentScreen = Screen.TICTACTOE
            }
        )

        Screen.TICTACTOE -> TicTacToeScreen(
            onFinish = { newScore ->
                score = newScore
                currentScreen = Screen.BET
            },
            onPlayerLose = {
                currentScreen = Screen.MENU
            },
            onScoreChange = { score = it },
            currentScore = score
        )


        Screen.BET -> BetScreen(
            score = score,
            onStop = {
                if (score > maxScore) maxScore = score
                currentScreen = Screen.MENU
            },
            onContinue = {
                val win = Random.nextBoolean()
                score = if (win) score * 2 else 0
                if (score == 0) {
                    if (score > maxScore) maxScore = score
                    currentScreen = Screen.MENU
                }
            }
        )
    }
}

@Composable
fun MainMenuScreen(maxScore: Int, onPlay: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Máxima puntuación: $maxScore", fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(40.dp))
        Button(onClick = onPlay) {
            Text("Jugar", fontSize = 22.sp)
        }
    }
}

@Composable
fun TicTacToeScreen(
    onFinish: (Int) -> Unit,
    onPlayerLose: () -> Unit,
    onScoreChange: (Int) -> Unit,
    currentScore: Int
) {
    var board by remember { mutableStateOf(List(9) { "" }) }
    var isPlayerTurn by remember { mutableStateOf(true) }
    var timeElapsed by remember { mutableStateOf(0) }

    LaunchedEffect(Unit) {
        while (true) {
            delay(1000)
            timeElapsed++
        }
    }

    LaunchedEffect(isPlayerTurn, board) {
        if (!isPlayerTurn) {
            delay(500)
            val emptyIndices = board.indices.filter { board[it].isEmpty() }
            if (emptyIndices.isNotEmpty()) {
                val randomIndex = emptyIndices.random()
                board = board.toMutableList().also { it[randomIndex] = "O" }
            }
            isPlayerTurn = true
        }
    }

    LaunchedEffect(board) {
        checkGameStatus(board)?.let { result ->
            when (result) {
                "X" -> {
                    onScoreChange(currentScore + 10)
                    onFinish(currentScore + 10)
                }
                "O" -> onPlayerLose()
                "Tie" -> board = List(9) { "" }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Tiempo: $timeElapsed s", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Text("Puntuación: $currentScore", fontSize = 20.sp)
        Spacer(Modifier.height(20.dp))

        for (i in 0 until 3) {
            Row {
                for (j in 0 until 3) {
                    val index = i * 3 + j
                    Box(
                        modifier = Modifier
                            .size(100.dp)
                            .border(2.dp, Color.Black)
                            .background(Color.White)
                            .clickable(
                                enabled = board[index] == "" && isPlayerTurn
                            ) {
                                board = board.toMutableList().also { it[index] = "X" }
                                isPlayerTurn = false
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            board[index],
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (board[index] == "X") Color.Blue else Color.Red
                        )
                    }
                }
            }
        }
    }
}

fun checkGameStatus(board: List<String>): String? {
    val lines = listOf(
        listOf(0, 1, 2),
        listOf(3, 4, 5),
        listOf(6, 7, 8),
        listOf(0, 3, 6),
        listOf(1, 4, 7),
        listOf(2, 5, 8),
        listOf(0, 4, 8),
        listOf(2, 4, 6)
    )

    for (line in lines) {
        val (a, b, c) = line
        if (board[a].isNotEmpty() && board[a] == board[b] && board[a] == board[c]) {
            return board[a] // "X" o "O"
        }
    }

    return if (board.all { it.isNotEmpty() }) "Tie" else null
}



@Composable
fun BetScreen(score: Int, onStop: () -> Unit, onContinue: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Juego de Apuestas", fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(20.dp))
        Text("Puntuación actual: $score", fontSize = 24.sp)
        Spacer(Modifier.height(40.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
            Button(onClick = onContinue) {
                Text("Seguir", fontSize = 20.sp)
            }
            Button(onClick = onStop) {
                Text("Parar", fontSize = 20.sp)
            }
        }
    }
}
