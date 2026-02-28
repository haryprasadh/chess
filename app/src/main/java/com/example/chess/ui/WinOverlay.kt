package com.example.chess.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.chess.chess.Winner

@Composable
fun WinOverlay(
    winner: Winner,
    onPlayAgain: () -> Unit,
    onDismiss: () -> Unit,
    playVictorySound: () -> Unit,
    modifier: Modifier = Modifier
) {
    LaunchedEffect(winner) { playVictorySound() }
    Box(modifier = modifier.fillMaxSize()) {
        Confetti(
            modifier = Modifier.fillMaxSize(),
            durationMs = 4500,
            onComplete = { }
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.3f)),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = when (winner) {
                        Winner.Human -> "Hooray, human won!"
                        Winner.Computer -> "Hooray, computer won!"
                        Winner.Draw -> "Draw!"
                    },
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(24.dp))
                Button(onClick = onDismiss) {
                    Text("Play again")
                }
            }
        }
    }
}
