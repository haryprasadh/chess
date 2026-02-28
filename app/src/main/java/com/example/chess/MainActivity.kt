package com.example.chess

import android.media.ToneGenerator
import android.media.AudioManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.chess.chess.BoardSquare
import com.example.chess.chess.GameState
import com.example.chess.chess.GameViewModel
import com.example.chess.ui.ChessBoard
import com.github.bhlangonijr.chesslib.Piece
import com.example.chess.ui.WinOverlay

class MainActivity : ComponentActivity() {
    private var toneGenerator: ToneGenerator? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        try {
            toneGenerator = ToneGenerator(AudioManager.STREAM_MUSIC, 80)
        } catch (_: Exception) { }
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = Color(0xFF1A1A1A)) {
                    val viewModel: GameViewModel = viewModel()
                    val state by viewModel.uiState.collectAsState()
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .statusBarsPadding()
                            .navigationBarsPadding()
                            .padding(horizontal = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Top
                    ) {
                        Spacer(modifier = Modifier.padding(top = 8.dp))
                        if (state.gameState == GameState.Playing) {
                            Text(
                                text = state.turnText,
                                style = MaterialTheme.typography.titleSmall,
                                color = Color.White,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )
                        }
                        ChessBoard(
                            squares = state.boardSquares.ifEmpty {
                                (0 until 64).map { i -> BoardSquare(i % 8, i / 8, Piece.NONE) }
                            },
                            legalMoveTargets = state.legalMoveTargets,
                            selectedSquare = state.selectedSquare,
                            onSquareClick = { f, r -> viewModel.onSquareClicked(f, r) },
                            modifier = Modifier.weight(1f).fillMaxWidth()
                        )
                        if (state.gameState == GameState.Idle) {
                            Spacer(modifier = Modifier.padding(top = 16.dp))
                            Button(
                                onClick = { viewModel.startNewGame() },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Play")
                            }
                            Spacer(modifier = Modifier.padding(bottom = 48.dp))
                        }
                    }
                    if (state.gameState == GameState.Won && state.winner != null) {
                        WinOverlay(
                            winner = state.winner!!,
                            onPlayAgain = { viewModel.dismissWinOverlay() },
                            onDismiss = { viewModel.dismissWinOverlay() },
                            playVictorySound = { playVictorySound() },
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }
        }
    }

    private fun playVictorySound() {
        try {
            toneGenerator?.apply {
                startTone(ToneGenerator.TONE_PROP_PROMPT, 200)
                startTone(ToneGenerator.TONE_PROP_ACK, 300)
                startTone(ToneGenerator.TONE_CDMA_CONFIRM, 400)
            }
        } catch (_: Exception) { }
    }

    override fun onDestroy() {
        super.onDestroy()
        toneGenerator?.release()
    }
}
