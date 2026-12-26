
package com.sarkartelecom.worker

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import android.util.Log

class SellerAccessibilityService : AccessibilityService() {

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        val pkg = event?.packageName?.toString() ?: return
        if (!pkg.contains("imo", true)) return

        val root = rootInActiveWindow ?: return
        val labels = mutableListOf<String>()
        collect(root, labels)

        Log.d("STCWorkers", "IMO visible labels: " + labels.take(80).joinToString(" | "))

        // উদাহরণ: নির্দিষ্ট কোনো টেক্সট পেলে ক্লিক করার লজিক
        // চেক করুন ইমোর স্ক্রিনে কী কী টেক্সট আসছে
    }

    private fun collect(n: AccessibilityNodeInfo?, out: MutableList<String>) {
        if (n == null || out.size >= 100) return

        val text = n.text?.toString()?.takeIf { it.isNotBlank() }
        val desc = n.contentDescription?.toString()?.takeIf { it.isNotBlank() }

        text?.let { out.add(it) }
        desc?.let { out.add(it) }

        // উদাহরণস্বরূপ, নির্দিষ্ট টেক্সট খুঁজে ক্লিক করা
        if (text == "Add User" || text == "Confirm" || desc == "Add User") {
            try {
                n.performAction(AccessibilityNodeInfo.ACTION_CLICK)
            } catch (e: Exception) {
                Log.e("STCWorker", "Click failed: ${e.message}")
            }
        }

        for (i in 0 until n.childCount) {
            collect(n.getChild(i), out)
        }
    }

    override fun onInterrupt() {}
}
