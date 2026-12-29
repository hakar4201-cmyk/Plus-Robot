package com.plusrobot

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent

class PlusAccessibilityService : AccessibilityService() {

    override fun onServiceConnected() {
        super.onServiceConnected()
        RobotController.service = this
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
    }

    override fun onInterrupt() {
        RobotController.service = null
    }

    override fun onDestroy() {
        RobotController.service = null
        super.onDestroy()
    }
}
