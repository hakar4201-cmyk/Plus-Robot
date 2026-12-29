package com.plusrobot

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.view.Gravity
import android.widget.*
import android.graphics.Color

class MainActivity : Activity() {

    private lateinit var status: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(24, 24, 24, 24)
            setBackgroundColor(Color.WHITE)
        }

        val title = TextView(this).apply {
            text = "PLUS ROBOT"
            textSize = 30f
            setTextColor(Color.BLACK)
            gravity = Gravity.CENTER
        }

        status = TextView(this).apply {
            text = "Ready"
            textSize = 18f
            gravity = Gravity.CENTER
            setTextColor(Color.DKGRAY)
        }

        val overlayButton = Button(this).apply {
            text = "ENABLE OVERLAY"
            setOnClickListener {
                if (Settings.canDrawOverlays(this@MainActivity)) {
                    showOverlay()
                } else {
                    val intent = Intent(
                        Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:$packageName")
                    )
                    startActivity(intent)
                }
            }
        }

        val accessibilityButton = Button(this).apply {
            text = "ENABLE ACCESSIBILITY"
            setOnClickListener {
                startActivity(
                    Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)
                )
            }
        }

        val stopButton = Button(this).apply {
            text = "STOP OVERLAY"
            setOnClickListener {
                stopService(
                    Intent(this@MainActivity, OverlayService::class.java)
                )
                status.text = "Overlay stopped"
            }
        }

        layout.addView(title)
        layout.addView(status)
        layout.addView(overlayButton)
        layout.addView(accessibilityButton)
        layout.addView(stopButton)

        setContentView(layout)
    }

    private fun showOverlay() {
        startService(
            Intent(this, OverlayService::class.java)
        )
        status.text = "Selection area displayed"
    }
}
