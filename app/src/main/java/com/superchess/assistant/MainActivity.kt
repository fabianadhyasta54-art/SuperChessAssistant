package com.superchess.assistant

import android.app.Activity
import android.os.Bundle
import android.view.Gravity
import android.widget.TextView
import android.widget.LinearLayout

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(24, 24, 24, 24)
        }

        val title = TextView(this).apply {
            text = "♟ SuperChess Assistant ♟"
            textSize = 26f
            gravity = Gravity.CENTER
        }

        val info = TextView(this).apply {
            text = "Aplikasi berhasil dijalankan!\\n\\nPapan catur akan kita buat berikutnya."

package com.superchess.assistant

import android.app.Activity
import android.os.Bundle
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import kotlin.math.abs

class MainActivity : Activity() {

    private lateinit var board: ChessBoard
    private lateinit var status: TextView
    private lateinit var rotateButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(12, 12, 12, 12)
        }

        val title = TextView(this).apply {
            text = "♟ SUPERCHESS ASSISTANT ♟"
            textSize = 23f
            gravity = Gravity.CENTER
            setPadding(0, 12, 0, 12)
        }

        status = TextView(this).apply {
            text = "Pilih bidak untuk memulai"
            textSize = 15f
            gravity = Gravity.CENTER
            setPadding(0, 8, 0, 8)
        }

        rotateButton = Button(this).apply {
            text = "↻ Putar Papan"
            setOnClickListener {
                board.flipBoard()
                status.text = if (board.flipped) {
                    "Orientasi: Hitam di bawah"
                } else {
                    "Orientasi: Putih di bawah"
                }
            }
        }

        board = ChessBoard(this) { message ->
            status.text = message
        }

        layout.addView(title)
        layout.addView(rotateButton)
        layout.addView(status)

        layout.addView(
            board,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        )

        setContentView(layout)
    }
}

class ChessBoard(
    context: android.content.Context,
    private val onStatus: (String) -> Unit
) : View(context) {

    private val pieces = arrayOf(
        "rnbqkbnr".toCharArray(),
        "pppppppp".toCharArray(),
        "........".toCharArray(),
        "........".toCharArray(),
        "........".toCharArray(),
        "........".toCharArray(),
        "PPPPPPPP".toCharArray(),
        "RNBQKBNR".toCharArray()
    )

    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)

    private var selectedRow = -1
    private var selectedCol = -1

    var flipped = false
        private set

    private var whiteKingMoved = false
    private var blackKingMoved = false
    private var whiteLeftRookMoved = false
    private var whiteRightRookMoved = false
    private var blackLeftRookMoved = false
    private var blackRightRookMoved = false

    private val symbols = mapOf(
        'K' to "♔", 'Q' to "♕",
        'R' to "♖", 'B' to "♗",
        'N' to "♘", 'P' to "♙",
        'k' to "♚", 'q' to "♛",
        'r' to "♜", 'b' to "♝",
        'n' to "♞", 'p' to "♟"
    )

    fun flipBoard() {
        flipped = !flipped
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val size = minOf(width, height).toFloat()
        val cell = size / 8f
        val left = (width - size) / 2f
        val top = (height - size) / 2f

        for (screenRow in 0..7) {
            for (screenCol in 0..7) {

                val row = if (flipped) 7 - screenRow else screenRow
                val col = if (flipped) 7 - screenCol else screenCol

                val x = left + screenCol * cell
                val y = top + screenRow * cell

                paint.color =
                    if ((screenRow + screenCol) % 2 == 0)
                        Color.rgb(238, 238, 210)
                    else
                        Color.rgb(118, 150, 86)

                canvas.drawRect(x, y, x + cell, y + cell, paint)

                if (row == selectedRow && col == selectedCol) {
                    paint.color = Color.argb(110, 255, 220, 0)
                    canvas.drawRect(x, y, x + cell, y + cell, paint)
                }

                val piece = pieces[row][col]

                if (piece != '.') {
                    paint.textSize = cell * 0.78f
                    paint.textAlign = Paint.Align.CENTER
                    paint.typeface =
                        android.graphics.Typeface.create(
                            "serif",
                            android.graphics.Typeface.NORMAL
                        )

                    paint.color =
                        if (piece.isUpperCase()) Color.WHITE
                        else Color.BLACK

                    canvas.drawText(
                        symbols[piece] ?: "",
                        x + cell / 2,
                        y + cell * 0.79f,
                        paint
                    )
                }
            }
        }
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (event.action == MotionEvent.ACTION_UP) {
            performClick()

            val size = minOf(width, height).toFloat()
            val cell = size / 8f
            val left = (width - size) / 2f
            val top = (height - size) / 2f

            val screenCol = ((event.x - left) / cell).toInt()
            val screenRow = ((event.y - top) / cell).toInt()

            if (screenRow !in 0..7 || screenCol !in 0..7) {
                return true
            }

            val row = if (flipped) 7 - screenRow else screenRow
            val col = if (flipped) 7 - screenCol else screenCol

            handleTap(row, col)
            invalidate()
        }

        return true
    }

    override fun performClick(): Boolean {
        super.performClick()
        return true
    }

    private fun handleTap(row: Int, col: Int) {
        val piece = pieces[row][col]

        if (selectedRow == -1) {
            if (piece == '.') {
                onStatus("Pilih bidak terlebih dahulu")
                return
            }

            selectedRow = row
            selectedCol = col
            onStatus("Bidak dipilih: ${squareName(row, col)}")
            return
        }

        if (row == selectedRow && col == selectedCol) {
            selectedRow = -1
            selectedCol = -1
            onStatus("Pilihan dibatalkan")
            return
        }

        if (piece != '.' &&
            piece.isUpperCase() == pieces[selectedRow][selectedCol].isUpperCase()
        ) {
            selectedRow = row
            selectedCol = col
            onStatus("Bidak dipilih: ${squareName(row, col)}")
            return
        }

        val fromRow = selectedRow
        val fromCol = selectedCol
        val movingPiece = pieces[fromRow][fromCol]

        if (movingPiece == 'K' || movingPiece == 'k') {
            if (abs(col - fromCol) == 2 && row == fromRow) {
                if (tryCastle(fromRow, fromCol, row, col)) {
                    selectedRow = -1
                    selectedCol = -1
                    invalidate()
                    return
                } else {
                    onStatus("Rokade tidak memenuhi syarat!")
                    return
                }
            }
        }

        movePiece(fromRow, fromCol, row, col)

        selectedRow = -1
        selectedCol = -1
        onStatus("Bidak dipindahkan ke ${squareName(row, col)}")
    }

    private fun tryCastle(
        row: Int,
        fromCol: Int,
        targetRow: Int,
        targetCol: Int
    ): Boolean {

        val white = pieces[row][fromCol] == 'K'

        if (targetRow != row) return false
        if (white && row != 7) return false
        if (!white && row != 0) return false

        val kingMoved = if (white) whiteKingMoved else blackKingMoved
        if (kingMoved) return false

        val short = targetCol == 6
        val long = targetCol == 2

        if (!short && !long) return false

        val rookCol = if (short) 7 else 0
        val rook = if (white) 'R' else 'r'

        if (pieces[row][rookCol] != rook) return false

        val rookMoved = when {
            white && short -> whiteRightRookMoved
            white && long -> whiteLeftRookMoved
            !white && short -> blackRightRookMoved
            else -> blackLeftRookMoved
        }

        if (rookMoved) return false

        val emptyCols = if (short) {
            listOf(5, 6)
        } else {
            listOf(1, 2, 3)
        }

        if (emptyCols.any { pieces[row][it] != '.' }) return false

        val enemyWhite = !white

        // Raja tidak boleh sedang skak.
        if (isSquareAttacked(row, 4, enemyWhite)) return false

        // Raja tidak boleh melewati petak yang diserang.
        val transitCol = if (short) 5 else 3
        if (isSquareAttacked(row, transitCol, enemyWhite)) return false

        // Raja tidak boleh berakhir di petak yang diserang.
        if (isSquareAttacked(row, targetCol, enemyWhite)) return false

        // Pindahkan raja dan benteng.
        pieces[row][4] = '.'
        pieces[row][targetCol] = if (white) 'K' else 'k'

        pieces[row][rookCol] = '.'
        pieces[row][if (short) 5 else 3] = rook

        if (white) {
            whiteKingMoved = true
        } else {
            blackKingMoved = true
        }

        onStatus(
            if (short) "Rokade pendek berhasil (O-O)!"
            else "Rokade panjang berhasil (O-O-O)!"
        )

        return true
    }

    private fun isSquareAttacked(
        targetRow: Int,
        targetCol: Int,
        byWhite: Boolean
    ): Boolean {

        for (r in 0..7) {
            for (c in 0..7) {

                val p = pieces[r][c]
                if (p == '.') continue
                if (p.isUpperCase() != byWhite) continue

                val type = p.lowercaseChar()
                val dr = targetRow - r
                val dc = targetCol - c

                when (type) {
                    'p' -> {
                        val direction = if (byWhite) -1 else 1
                        if (dr == direction && abs(dc) == 1) return true
                    }

                    'n' -> {
                        if ((abs(dr) == 2 && abs(dc) == 1) ||
                            (abs(dr) == 1 && abs(dc) == 2)
                        ) return true
                    }

                    'k' -> {
                        if (maxOf(abs(dr), abs(dc)) == 1) return true
                    }

                    'b', 'r', 'q' -> {
                        val diagonal = abs(dr) == abs(dc) && dr != 0
                        val straight = (dr == 0) != (dc == 0)

                        val valid = when (type) {
                            'b' -> diagonal
                            'r' -> straight
                            else -> diagonal || straight
                        }

                        if (valid && pathClear(r, c, targetRow, targetCol)) {
                            return true
                        }
                    }
                }
            }
        }

        return false
    }

    private fun pathClear(
        r1: Int,
        c1: Int,
        r2: Int,
        c2: Int
    ): Boolean {

        val dr = (r2 - r1).compareTo(0)
        val dc = (c2 - c1).compareTo(0)

        var r = r1 + dr
        var c = c1 + dc

        while (r != r2 || c != c2) {
            if (pieces[r][c] != '.') return false
            r += dr
            c += dc
        }

        return true
    }

    private fun movePiece(
        fromRow: Int,
        fromCol: Int,
        toRow: Int,
        toCol: Int
    ) {
        val piece = pieces[fromRow][fromCol]

        if (piece == 'K') whiteKingMoved = true
        if (piece == 'k') blackKingMoved = true

        if (piece == 'R' && fromRow == 7 && fromCol == 0)
            whiteLeftRookMoved = true
wc -l app/src/main/java/com/superchess/assistant/MainActivity.kt
        if (piece == 'R' && fromRow == 7 && fromCol == 7)
            whiteRightRookMoved = true

        if (piece == 'r' && fromRow == 0 && fromCol == 0)
            blackLeftRookMoved = true

        if (piece == 'r' && fromRow == 0 && fromCol == 7)
            blackRightRookMoved = true

        pieces[toRow][toCol] = piece
        pieces[fromRow][fromCol] = '.'
    }
wc -l app/src/main/java/com/superchess/assistant/MainActivity.kt

    private fun squareName(row: Int, col: Int): String {
        return "${'a' + col}${8 - row}"
    }
}

            textSize = 18f
            gravity = Gravity.CENTER
            setPadding(0, 30, 0, 0)
        }

        layout.addView(title)
        layout.addView(info)
        setContentView(layout)
    }
}
gradle assembleDebug
ls -lh app/build/outputs/apk/debug/

cat app/src/main/java/com/superchess/assistant/MainActivity.kt

wc -l app/src/main/java/com/superchess/assistant/MainActivity.kt

pwd


