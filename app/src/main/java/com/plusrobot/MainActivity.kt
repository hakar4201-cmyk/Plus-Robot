
package com.plusrobot

import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.media.projection.MediaProjectionManager
import android.view.Gravity
import android.widget.*
import android.graphics.Color
import android.os.Build

class MainActivity : Activity() {

    private lateinit var status: TextView
    private lateinit var projectionManager: MediaProjectionManager
    private val scanner = PlusScanController()
    private val captureRequest = 1001

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        projectionManager = getSystemService(
            MEDIA_PROJECTION_SERVICE
        ) as MediaProjectionManager

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(25, 25, 25, 25)
            setBackgroundColor(Color.WHITE)
        }

        val title = TextView(this).apply {
            text = "PLUS ROBOT"
            textSize = 30f
            setTextColor(Color.BLACK)
            gravity = Gravity.CENTER
        }

        status = TextView(this).apply {
            text = "READY"
            textSize = 18f
            gravity = Gravity.CENTER
            setTextColor(Color.DKGRAY)
        }

        val overlayButton = Button(this).apply {
            text = "ENABLE OVERLAY"
            setOnClickListener {
                if (!Settings.canDrawOverlays(this@MainActivity)) {
                    startActivity(
                        Intent(
                            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                            Uri.parse("package:$packageName")
                        )
                    )
                } else {
                    startOverlay()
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

        val startButton = Button(this).apply {
            text = "START SCAN"
            setOnClickListener {
                if (!Settings.canDrawOverlays(this@MainActivity)) {
                    status.text = "ENABLE OVERLAY FIRST"
                    return@setOnClickListener
                }

                if (RobotController.service == null) {
                    status.text = "ENABLE ACCESSIBILITY FIRST"
                    return@setOnClickListener
                }

                if (ScreenCaptureService.latestBitmap == null) {
                    status.text = "STARTING SCREEN CAPTURE..."
                    startActivityForResult(
                        projectionManager.createScreenCaptureIntent(),
                        captureRequest
                    )
                    return@setOnClickListener
                }

                status.text = "SCANNING..."

                scanner.start { result ->
                    status.text = result
                }
            }
        }

        val stopButton = Button(this).apply {
            text = "STOP"
            setOnClickListener {
                scanner.stop()
                stopService(
                    Intent(this@MainActivity, OverlayService::class.java)
                )
                stopService(
                    Intent(this@MainActivity, ScreenCaptureService::class.java)
                )
                status.text = "STOPPED"
            }
        }

        layout.addView(title)
        layout.addView(status)
        layout.addView(overlayButton)
        layout.addView(accessibilityButton)
        layout.addView(startButton)
        layout.addView(stopButton)

        setContentView(layout)
    }

    private fun startOverlay() {
        startService(
            Intent(this, OverlayService::class.java)
        )
        status.text = "OVERLAY ACTIVE"
    }

    @Deprecated("Deprecated in Android")
    override fun onActivityResult(
        requestCode: Int,
        resultCode: Int,
        data: Intent?
    ) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == captureRequest &&
            resultCode == RESULT_OK &&
            data != null
        ) {
            val serviceIntent = Intent(
                this,
                ScreenCaptureService::class.java
            ).apply {
                putExtra("resultCode", resultCode)
                putExtra("data", data)
            }

            if (Build.VERSION.SDK_INT >= 26) {
                startForegroundService(serviceIntent)
            } else {
                startService(serviceIntent)
            }

            startOverlay()
            status.text = "SCREEN CAPTURE STARTED"
        } else {
            status.text = "PERMISSION DENIED"
        }
    }

    override fun onDestroy() {
        scanner.stop()
        super.onDestroy()
    }
}
