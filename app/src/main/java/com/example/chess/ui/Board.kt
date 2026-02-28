package com.example.chess.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.chess.chess.BoardSquare
import com.github.bhlangonijr.chesslib.Piece

@Composable
fun ChessBoard(
    squares: List<BoardSquare>,
    legalMoveTargets: Set<Pair<Int, Int>>,
    selectedSquare: Pair<Int, Int>?,
    onSquareClick: (Int, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val lightColor = Color(0xFFF0D9B5)
    val darkColor = Color(0xFFB58863)
    val highlightColor = Color(0xFF7FC97F)
    val targetColor = Color(0x807FC97F)

    LazyVerticalGrid(
        columns = GridCells.Fixed(8),
        modifier = modifier.aspectRatio(1f)
    ) {
        itemsIndexed(squares) { index, sq ->
            val isLight = (sq.file + sq.rank) % 2 == 0
            val isSelected = selectedSquare == Pair(sq.file, sq.rank)
            val isTarget = Pair(sq.file, sq.rank) in legalMoveTargets
            Box(
                modifier = Modifier
                    .aspectRatio(1f)
                    .background(
                        when {
                            isSelected -> highlightColor
                            isTarget -> targetColor
                            isLight -> lightColor
                            else -> darkColor
                        }
                    )
                    .then(
                        if (isSelected) Modifier.border(2.dp, Color(0xFF4CAF50))
                        else Modifier
                    )
                    .clickable { onSquareClick(sq.file, sq.rank) },
                contentAlignment = Alignment.Center
            ) {
                if (sq.piece != null && sq.piece != Piece.NONE) {
                    Text(
                        text = pieceToChar(sq.piece).toString(),
                        fontSize = 28.sp
                    )
                }
            }
        }
    }
}

private fun pieceToChar(piece: Piece): Char {
    return when (piece) {
        Piece.WHITE_KING -> '♔'
        Piece.WHITE_QUEEN -> '♕'
        Piece.WHITE_ROOK -> '♖'
        Piece.WHITE_BISHOP -> '♗'
        Piece.WHITE_KNIGHT -> '♘'
        Piece.WHITE_PAWN -> '♙'
        Piece.BLACK_KING -> '♚'
        Piece.BLACK_QUEEN -> '♛'
        Piece.BLACK_ROOK -> '♜'
        Piece.BLACK_BISHOP -> '♝'
        Piece.BLACK_KNIGHT -> '♞'
        Piece.BLACK_PAWN -> '♟'
        else -> ' '
    }
}
