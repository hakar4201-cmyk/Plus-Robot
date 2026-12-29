package com.plusrobot

import android.content.Context
import android.content.Intent
import android.provider.Settings
import android.net.Uri

class PlusRobotManager(private val context: Context) {

    fun startOverlay() {
        if (!Settings.canDrawOverlays(context)) {
            val intent = Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:${context.packageName}")
            ).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
            return
        }

        context.startService(
            Intent(context, OverlayService::class.java)
        )
    }

    fun stopOverlay() {
        context.stopService(
            Intent(context, OverlayService::class.java)
        )
    }

    fun startCapture() {
        context.startActivity(
            Intent(context, MainActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        )
    }
}
