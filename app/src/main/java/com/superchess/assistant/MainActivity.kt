package com.superchess.assistant

import android.app.Activity
import android.os.Bundle
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Color
import android.view.View
import android.view.MotionEvent
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Button
import android.widget.Toast

class MainActivity : Activity() {

    private lateinit var boardView: ChessBoard
    private lateinit var status: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this)
        layout.orientation = LinearLayout.VERTICAL
        layout.setPadding(12, 12, 12, 12)

        status = TextView(this)
        status.textSize = 18f
        status.text = "Giliran: Putih"
        layout.addView(status)

        boardView = ChessBoard()
        layout.addView(
            boardView,
            LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        )

        val controls = LinearLayout(this)

        val rotate = Button(this)
        rotate.text = "Putar 180°"
        rotate.setOnClickListener {
            boardView.rotated = !boardView.rotated
            boardView.invalidate()
        }

        val reset = Button(this)
        reset.text = "Reset"
        reset.setOnClickListener {
            boardView.reset()
        }

        controls.addView(rotate, LinearLayout.LayoutParams(0, -2, 1f))
        controls.addView(reset, LinearLayout.LayoutParams(0, -2, 1f))
        layout.addView(controls)

        setContentView(layout)
    }

    inner class ChessBoard : View(this@MainActivity) {

        private val paint = Paint(Paint.ANTI_ALIAS_FLAG)

        private val pieces = arrayOf(
            charArrayOf('r','n','b','q','k','b','n','r'),
            charArrayOf('p','p','p','p','p','p','p','p'),
            charArrayOf('.','.','.','.','.','.','.','.'),
            charArrayOf('.','.','.','.','.','.','.','.'),
            charArrayOf('.','.','.','.','.','.','.','.'),
            charArrayOf('.','.','.','.','.','.','.','.'),
            charArrayOf('P','P','P','P','P','P','P','P'),
            charArrayOf('R','N','B','Q','K','B','N','R')
        )

        var rotated = false
        private var selectedRow = -1
        private var selectedCol = -1
        private var whiteTurn = true
        private var whiteKingMoved = false
        private var blackKingMoved = false
        private val movedRooks = mutableSetOf<String>()

        private val symbols = mapOf(
            'K' to "♔", 'Q' to "♕",
            'R' to "♖", 'B' to "♗",
            'N' to "♘", 'P' to "♙",
            'k' to "♚", 'q' to "♛",
            'r' to "♜", 'b' to "♝",
            'n' to "♞", 'p' to "♟"
        )

        fun reset() {
            val initial = arrayOf(
                "rnbqkbnr", "pppppppp",
                "........", "........",
                "........", "........",
                "PPPPPPPP", "RNBQKBNR"
            )
            for (r in 0..7) {
                for (c in 0..7) {
                    pieces[r][c] = initial[r][c]
                }
            }
            whiteTurn = true
            whiteKingMoved = false
            blackKingMoved = false
            movedRooks.clear()
            selectedRow = -1
            selectedCol = -1
            status.text = "Giliran: Putih"
            invalidate()
        }

        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)

            val size = minOf(width, height) / 8f
            val left = (width - size * 8) / 2f
            val top = (height - size * 8) / 2f

            for (r in 0..7) {
                for (c in 0..7) {
                    val rr = if (rotated) 7-r else r
                    val cc = if (rotated) 7-c else c

                    paint.color =
                        if ((r+c)%2 == 0) Color.rgb(238,238,210)
                        else Color.rgb(118,150,86)

                    canvas.drawRect(
                        left+c*size, top+r*size,
                        left+(c+1)*size, top+(r+1)*size,
                        paint
                    )

                    if (rr == selectedRow && cc == selectedCol) {
                        paint.color = Color.YELLOW
                        paint.alpha = 120
                        canvas.drawRect(
                            left+c*size, top+r*size,
                            left+(c+1)*size, top+(r+1)*size,
                            paint
                        )
                        paint.alpha = 255
                    }

                    val piece = pieces[rr][cc]
                    if (piece != '.') {
                        paint.color = if (piece.isUpperCase())
                            Color.WHITE else Color.BLACK
                        paint.textSize = size * 0.75f
                        paint.textAlign = Paint.Align.CENTER
                        canvas.drawText(
                            symbols[piece] ?: "",
                            left+(c+0.5f)*size,
                            top+(r+0.75f)*size,
                            paint
                        )
                    }
                }
            }
        }

        override fun onTouchEvent(event: MotionEvent): Boolean {
            if (event.action != MotionEvent.ACTION_UP) return true

            val size = minOf(width, height) / 8f
            val left = (width-size*8)/2f
            val top = (height-size*8)/2f

            val c = ((event.x-left)/size).toInt()
            val r = ((event.y-top)/size).toInt()

            if (r !in 0..7 || c !in 0..7) return true

            val row = if (rotated) 7-r else r
            val col = if (rotated) 7-c else c

            if (selectedRow == -1) {
                val p = pieces[row][col]
                if (p == '.') return true

                if (p.isUpperCase() != whiteTurn) return true

                selectedRow = row
                selectedCol = col
            } else {
                val piece = pieces[selectedRow][selectedCol]

                if (row == selectedRow && col == selectedCol) {
                    selectedRow = -1
                    selectedCol = -1
                } else if (pieces[row][col] != '.' &&
                    pieces[row][col].isUpperCase() == whiteTurn) {
                    selectedRow = row
                    selectedCol = col
                } else if (canMove(selectedRow, selectedCol, row, col)) {
                    movePiece(selectedRow, selectedCol, row, col)
                    whiteTurn = !whiteTurn
                    status.text = if (whiteTurn)
                        "Giliran: Putih" else "Giliran: Hitam"
                    selectedRow = -1
                    selectedCol = -1
                } else {
                    Toast.makeText(
                        this@MainActivity,
                        "Langkah tidak valid",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }

            invalidate()
            return true
        }

        private fun canMove(fr: Int, fc: Int, tr: Int, tc: Int): Boolean {
            val p = pieces[fr][fc]
            val dr = tr-fr
            val dc = tc-fc

            if (fr == tr && fc == tc) return false

            val target = pieces[tr][tc]
            if (target != '.' && target.isUpperCase() == p.isUpperCase())
                return false

            return when (p.lowercaseChar()) {
                'p' -> {
                    val dir = if (p.isUpperCase()) -1 else 1
                    val start = if (p.isUpperCase()) 6 else 1
                    if (dc == 0 && target == '.') {
                        dr == dir || (fr == start &&
                            dr == 2*dir &&
                            pieces[fr+dir][fc] == '.')
                    } else {
                        kotlin.math.abs(dc) == 1 &&
                            dr == dir && target != '.'
                    }
                }
                'n' -> kotlin.math.abs(dr)*kotlin.math.abs(dc) == 2
                'k' -> {
                    if (kotlin.math.abs(dc) == 2 && dr == 0) {
                        canCastle(p.isUpperCase(), dc)
                    } else {
                        kotlin.math.abs(dr) <= 1 &&
                            kotlin.math.abs(dc) <= 1
                    }
                }
                'r' -> (dr == 0 || dc == 0) && clearPath(fr,fc,tr,tc)
                'b' -> kotlin.math.abs(dr) == kotlin.math.abs(dc) &&
                    clearPath(fr,fc,tr,tc)
                'q' -> (dr == 0 || dc == 0 ||
                    kotlin.math.abs(dr) == kotlin.math.abs(dc)) &&
                    clearPath(fr,fc,tr,tc)
                else -> false
            }
        }

        private fun clearPath(fr:Int, fc:Int, tr:Int, tc:Int): Boolean {
            val dr = (tr-fr).compareTo(0)
            val dc = (tc-fc).compareTo(0)
            var r = fr+dr
            var c = fc+dc

            while (r != tr || c != tc) {
                if (pieces[r][c] != '.') return false
                r += dr
                c += dc
            }
            return true
        }

        private fun canCastle(white:Boolean, dc:Int):Boolean {
            if (white && whiteKingMoved) return false
            if (!white && blackKingMoved) return false

            val row = if (white) 7 else 0
            val rookCol = if (dc > 0) 7 else 0
            val key = "$row-$rookCol"

            if (key in movedRooks) return false
            if (pieces[row][rookCol] != if (white) 'R' else 'r')
                return false

            val range = if (dc > 0) 5..6 else 1..3
            return range.all { pieces[row][it] == '.' }
        }

        private fun movePiece(fr:Int, fc:Int, tr:Int, tc:Int) {
            val piece = pieces[fr][fc]

            if (piece.lowercaseChar() == 'k' && kotlin.math.abs(tc-fc) == 2) {
                val rookCol = if (tc > fc) 7 else 0
                val newRookCol = if (tc > fc) tc-1 else tc+1
                pieces[tr][newRookCol] = pieces[fr][rookCol]
                pieces[fr][rookCol] = '.'
            }

            if (piece == 'K') whiteKingMoved = true
            if (piece == 'k') blackKingMoved = true

            if (piece.lowercaseChar() == 'r') {
                movedRooks.add("$fr-$fc")
            }

            pieces[tr][tc] = piece
            pieces[fr][fc] = '.'
        }
    }
}

