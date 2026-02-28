package com.example.chess.chess

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.github.bhlangonijr.chesslib.Board
import com.github.bhlangonijr.chesslib.Piece
import com.github.bhlangonijr.chesslib.Side
import com.github.bhlangonijr.chesslib.Square
import com.github.bhlangonijr.chesslib.move.Move
import com.github.bhlangonijr.chesslib.move.MoveGenerator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.random.Random

data class BoardSquare(val file: Int, val rank: Int, val piece: Piece?)

enum class GameState { Idle, Playing, Won }

enum class Winner { Human, Computer, Draw }

data class GameUiState(
    val gameState: GameState = GameState.Idle,
    val humanSide: Side? = null,
    val boardSquares: List<BoardSquare> = emptyList(),
    val legalMoveTargets: Set<Pair<Int, Int>> = emptySet(),
    val selectedSquare: Pair<Int, Int>? = null,
    val turnText: String = "",
    val winner: Winner? = null,
    val isComputerThinking: Boolean = false
)

class GameViewModel : ViewModel() {
    private val board = Board()
    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    fun startNewGame() {
        board.loadFromFen(Board().fen)
        val humanSide = if (Random.nextBoolean()) Side.WHITE else Side.BLACK
        _uiState.value = GameUiState(
            gameState = GameState.Playing,
            humanSide = humanSide,
            boardSquares = mapBoardToSquares(),
            turnText = if (board.sideToMove == humanSide) "Your turn" else "Computer thinking…",
            isComputerThinking = board.sideToMove != humanSide
        )
        if (board.sideToMove != humanSide) {
            viewModelScope.launch { playComputerMove() }
        }
    }

    fun onSquareClicked(file: Int, rank: Int) {
        val state = _uiState.value
        if (state.gameState != GameState.Playing || state.humanSide == null) return
        if (state.isComputerThinking) return
        if (board.sideToMove != state.humanSide) return

        val square = toSquare(file, rank)
        val piece = board.getPiece(square)
        val isHumanPiece = piece != Piece.NONE && piece.pieceSide == state.humanSide

        if (state.selectedSquare != null) {
            val (fromFile, fromRank) = state.selectedSquare
            if (Pair(file, rank) in state.legalMoveTargets) {
                makeMove(fromFile, fromRank, file, rank)
                return
            }
            if (isHumanPiece) {
                selectSquare(file, rank)
            } else {
                _uiState.update { state -> state.copy(selectedSquare = null, legalMoveTargets = emptySet()) }
            }
        } else {
            if (isHumanPiece) selectSquare(file, rank)
        }
    }

    private fun selectSquare(file: Int, rank: Int) {
        val state = _uiState.value
        val humanSide = state.humanSide ?: return
        val square = toSquare(file, rank)
        val piece = board.getPiece(square)
        if (piece == Piece.NONE || piece.pieceSide != humanSide) return

        val moves = MoveGenerator.generateLegalMoves(board).filter { move -> move.from == square }
        val targets = moves.map { move -> fromSquare(move.to) }.toSet()
        _uiState.update { state ->
            state.copy(
                selectedSquare = Pair(file, rank),
                legalMoveTargets = targets
            )
        }
    }

    private fun makeMove(fromFile: Int, fromRank: Int, toFile: Int, toRank: Int) {
        val from = toSquare(fromFile, fromRank)
        val to = toSquare(toFile, toRank)
        val move = MoveGenerator.generateLegalMoves(board).find { m -> m.from == from && m.to == to } ?: return
        board.doMove(move)
        _uiState.update { state ->
            state.copy(
                boardSquares = mapBoardToSquares(),
                selectedSquare = null,
                legalMoveTargets = emptySet(),
                isComputerThinking = board.sideToMove != _uiState.value.humanSide,
                turnText = if (board.sideToMove == _uiState.value.humanSide) "Your turn" else "Computer thinking…"
            )
        }
        checkGameOver()
        if (_uiState.value.gameState != GameState.Won && board.sideToMove != _uiState.value.humanSide) {
            viewModelScope.launch { playComputerMove() }
        }
    }

    private suspend fun playComputerMove() {
        delay(400)
        withContext(Dispatchers.Default) {
            val moves = MoveGenerator.generateLegalMoves(board)
            if (moves.isEmpty()) return@withContext
            val move = moves[Random.nextInt(moves.size)]
            board.doMove(move)
        }
        _uiState.update { state ->
            state.copy(
                boardSquares = mapBoardToSquares(),
                isComputerThinking = false,
                turnText = if (board.sideToMove == state.humanSide) "Your turn" else "Computer thinking…"
            )
        }
        checkGameOver()
        if (_uiState.value.gameState != GameState.Won && board.sideToMove == _uiState.value.humanSide) {
            // human turn, nothing to do
        }
    }

    private fun checkGameOver() {
        val state = _uiState.value
        val humanSide = state.humanSide ?: return
        val winner = when {
            board.isMated -> if (board.sideToMove == humanSide) Winner.Computer else Winner.Human
            board.isDraw -> Winner.Draw
            else -> return
        }
        _uiState.update { state ->
            state.copy(
                gameState = GameState.Won,
                winner = winner
            )
        }
    }

    fun dismissWinOverlay() {
        _uiState.update { state ->
            state.copy(
                gameState = GameState.Idle,
                humanSide = null,
                winner = null,
                boardSquares = emptyList(),
                turnText = ""
            )
        }
    }


    // Display: row 0 = top = computer, row 7 = bottom = human.
    private fun mapBoardToSquares(): List<BoardSquare> {
        val humanSide = _uiState.value.humanSide ?: Side.WHITE
        return (0 until 8).flatMap { r ->
            (0 until 8).map { f ->
                val file = if (humanSide == Side.BLACK) 7 - f else f
                val rank = if (humanSide == Side.WHITE) 7 - r else r
                val sq = squareFromFileRank(file, rank)
                BoardSquare(f, r, board.getPiece(sq))
            }
        }
    }

    private fun toSquare(file: Int, rank: Int): Square {
        val humanSide = _uiState.value.humanSide ?: Side.WHITE
        val f = if (humanSide == Side.BLACK) 7 - file else file
        val r = if (humanSide == Side.WHITE) 7 - rank else rank
        return squareFromFileRank(f, r)
    }

    private fun fromSquare(square: Square): Pair<Int, Int> {
        val humanSide = _uiState.value.humanSide ?: Side.WHITE
        val name = square.name
        val f = name[0].lowercaseChar().code - 'a'.code
        val r = name[1].digitToInt() - 1
        return Pair(
            if (humanSide == Side.BLACK) 7 - f else f,
            if (humanSide == Side.WHITE) 7 - r else r
        )
    }

    private fun squareFromFileRank(file: Int, rank: Int): Square {
        return Square.squareAt(rank * 8 + file)
    }

    private fun MutableStateFlow<GameUiState>.update(block: (GameUiState) -> GameUiState) {
        value = block(value)
    }
}
