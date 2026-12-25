package com.bouda.skydive

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {

    private lateinit var statusView: TextView
    private lateinit var accStatus: TextView
    private lateinit var overlayStatus: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        statusView = TextView(this).apply {
            text = "BoudaAgent Pro"
            textSize = 24f
        }

        accStatus = TextView(this).apply { textSize = 16f }
        overlayStatus = TextView(this).apply { textSize = 16f }

        val openAccessibility = Button(this).apply {
            text = "1) تفعيل إمكانية الوصول"
            setOnClickListener {
                startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
            }
        }

        val openOverlay = Button(this).apply {
            text = "2) إذن الظهور فوق التطبيقات"
            setOnClickListener {
                startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION))
            }
        }

        val testBtn = Button(this).apply {
            text = "3) اختبار سريع (Dry-Run)"
            setOnClickListener {
                runQuickCheck()
            }
        }

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 96, 48, 48)
            addView(statusView)
            addView(accStatus)
            addView(overlayStatus)
            addView(openAccessibility)
            addView(openOverlay)
            addView(testBtn)
        }

        setContentView(root)
        refreshStates()
    }

    override fun onResume() {
        super.onResume()
        refreshStates()
    }

    private fun refreshStates() {
        val overlayOk = Settings.canDrawOverlays(this)
        val enabledServices = Settings.Secure.getString(
            contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        ) ?: ""
        val accOk = enabledServices.contains(packageName, ignoreCase = true)

        accStatus.text = "إمكانية الوصول: " + if (accOk) "مفعّل ✅" else "مقفول ❌"
        overlayStatus.text = "الظهور فوق التطبيقات: " + if (overlayOk) "مسموح ✅" else "مقفول ❌"
    }

    private fun runQuickCheck() {
        try {
            // محاولة آمنة للتحقق من وجود AgentController بدون كسر البناء
            Class.forName("com.bouda.skydive.AgentController")
            Toast.makeText(this, "المتحكم جاهز — فحص سريع ناجح", Toast.LENGTH_SHORT).show()
        } catch (_: Throwable) {
            Toast.makeText(this, "تحذير: AgentController غير موجود", Toast.LENGTH_SHORT).show()
        }
    }
}
