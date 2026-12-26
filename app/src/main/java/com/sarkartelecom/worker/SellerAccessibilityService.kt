package com.sarkartelecom.worker
import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo
import android.util.Log
class SellerAccessibilityService:AccessibilityService() {
 override fun onAccessibilityEvent(event:AccessibilityEvent?) {
  val pkg=event?.packageName?.toString() ?: return
  if(!pkg.contains("imo",true)) return
  val root=rootInActiveWindow ?: return
  val labels=mutableListOf<String>(); collect(root,labels)
  Log.d("STCWorker","IMO visible labels: "+labels.take(80).joinToString(" | "))
 }
 private fun collect(n:AccessibilityNodeInfo?, out:MutableList<String>) {
  if(n==null || out.size>=100) return
  n.text?.toString()?.takeIf{it.isNotBlank()}?.let{out.add(it)}
  n.contentDescription?.toString()?.takeIf{it.isNotBlank()}?.let{out.add(it)}
  for(i in 0 until n.childCount) collect(n.getChild(i),out)
 }
 override fun onInterrupt() {}
}
