package com.example.apexaimlab

import android.app.Activity
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.graphics.Color

class MainActivity : Activity() {
    private lateinit var table: PoolTableView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.decorView.systemUiVisibility =
            View.SYSTEM_UI_FLAG_FULLSCREEN or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.rgb(12, 23, 28))
        }
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = android.view.Gravity.CENTER_VERTICAL
            setPadding(8, 4, 8, 4)
        }
        val title = TextView(this).apply {
            text = "APEX AIM LAB  •  OFFLINE"
            textSize = 16f
            setTextColor(Color.WHITE)
        }
        header.addView(title, LinearLayout.LayoutParams(0, -2, 1f))

        table = PoolTableView(this)
        val cueButton = Button(this).apply {
            text = "Tia bi trắng: ON"
            setOnClickListener {
                table.showCueLine = !table.showCueLine
                text = if (table.showCueLine) "Tia bi trắng: ON" else "Tia bi trắng: OFF"
                table.invalidate()
            }
        }
        val objectButton = Button(this).apply {
            text = "Tia bi mục tiêu: ON"
            setOnClickListener {
                table.showObjectLine = !table.showObjectLine
                text = if (table.showObjectLine) "Tia bi mục tiêu: ON" else "Tia bi mục tiêu: OFF"
                table.invalidate()
            }
        }
        header.addView(cueButton)
        header.addView(objectButton)
        root.addView(header)
        root.addView(table, LinearLayout.LayoutParams(-1, 0, 1f))

        val footer = TextView(this).apply {
            text = "Kéo bi trắng / bi vàng để đổi vị trí • Kéo điểm ngắm để đổi hướng • Aim Guide mô phỏng: OFF (hai tia vẫn bật)"
            textSize = 12f
            setTextColor(Color.LTGRAY)
            gravity = android.view.Gravity.CENTER
            setPadding(8, 6, 8, 10)
        }
        root.addView(footer)
        setContentView(root)
    }
}
