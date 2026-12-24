package com.bouda.skydive

import android.accessibilityservice.AccessibilityService
import android.view.accessibility.AccessibilityEvent

class SkydiveAccessibilityService : AccessibilityService() {
    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // هنا هنستقبل أحداث الشاشة ونقرأ عناصر الواجهة
    }

    override fun onInterrupt() {
        // يتم استدعاؤها لو الخدمة اتعطلت
    }
}
