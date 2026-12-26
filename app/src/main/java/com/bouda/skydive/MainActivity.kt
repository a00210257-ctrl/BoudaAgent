package com.bouda.skydive

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {

    private lateinit var accStatus: TextView
    private lateinit var overlayStatus: TextView
    private lateinit var planPreview: TextView
    private lateinit var commandInput: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val title = TextView(this).apply {
            text = "BoudaAgent Pro"
            textSize = 24f
        }

        accStatus = TextView(this).apply { textSize = 15f }
        overlayStatus = TextView(this).apply { textSize = 15f }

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

        commandInput = EditText(this).apply {
            hint = "اكتب أمرك هنا: افتح الوتس ابعت لاحمد رساله عامل ايه"
        }

        planPreview = TextView(this).apply {
            text = "الخطة هتظهر هنا قبل التنفيذ"
            textSize = 14f
        }

        val planBtn = Button(this).apply {
            text = "3) فهم الأمر وتجهيز الخطة"
            setOnClickListener {
                val cmd = commandInput.text.toString()
                if (cmd.isBlank()) {
                    Toast.makeText(this@MainActivity, "اكتب أمر الأول", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }
                val plan = CommandPlanner.plan(cmd)
                val candidates = plan.contactQuery?.let { CommandPlanner.expandNameCandidates(it) }.orEmpty()
                planPreview.text = buildString {
                    appendLine("التطبيق: ${plan.appLabel} (${plan.packageName})")
                    if (plan.contactQuery != null) {
                        appendLine("الاسم والبدائل: $candidates")
                        appendLine("الرسالة: ${plan.messageBody}")
                    }
                    appendLine("الخطوات:")
                    plan.steps.forEachIndexed { i, s ->
                        appendLine("${i + 1}. ${s.action} -> ${s.value.ifBlank { s.target }}")
                    }
                }
            }
        }

        val runAppBtn = Button(this).apply {
            text = "4) تنفيذ فتح التطبيق الآن"
            setOnClickListener {
                val cmd = commandInput.text.toString().ifBlank { "افتح الوتس" }
                val plan = CommandPlanner.plan(cmd)
                val launchIntent = packageManager.getLaunchIntentForPackage(plan.packageName)
                if (launchIntent != null) {
                    startActivity(launchIntent)
                } else {
                    Toast.makeText(this@MainActivity, "التطبيق مش متثبت: ${plan.appLabel}", Toast.LENGTH_SHORT).show()
                }
            }
        }

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(40, 80, 40, 40)
            addView(title)
            addView(accStatus)
            addView(overlayStatus)
            addView(openAccessibility)
            addView(openOverlay)
            addView(commandInput)
            addView(planBtn)
            addView(runAppBtn)
            addView(planPreview)
        }

        setContentView(ScrollView(this).apply { addView(root) })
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
}
