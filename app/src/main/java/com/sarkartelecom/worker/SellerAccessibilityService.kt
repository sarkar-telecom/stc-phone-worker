package com.sarkartelecom.worker

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent

/**
 * STC Worker - Safe Accessibility Base
 *
 * Only listens for IMO events.
 * Does not collect or log personal screen information.
 * Does not click buttons or perform automated actions.
 */
class SellerAccessibilityService : AccessibilityService() {

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        val packageName = event?.packageName?.toString() ?: return

        if (!packageName.contains("imo", ignoreCase = true)) {
            return
        }

        // Safe base only.
        // No screen scraping, logging, clicking or gestures.
        // Add User controls will be implemented after validation.
    }

    override fun onInterrupt() {
        // No ongoing action to interrupt.
    }
}