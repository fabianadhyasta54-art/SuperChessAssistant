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
            textSize = 18f
            gravity = Gravity.CENTER
            setPadding(0, 30, 0, 0)
        }

        layout.addView(title)
        layout.addView(info)
        setContentView(layout)
    }
}
