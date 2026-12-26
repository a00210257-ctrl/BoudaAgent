package com.bouda.skydive

data class AgentStep(
    val action: String,
    val target: String,
    val value: String = ""
)

data class AgentPlan(
    val packageName: String,
    val appLabel: String,
    val contactQuery: String?,
    val messageBody: String?,
    val steps: List<AgentStep>
)

object CommandPlanner {

    private val appAliases = mapOf(
        "الوتس" to ("com.whatsapp" to "WhatsApp"),
        "واتس" to ("com.whatsapp" to "WhatsApp"),
        "واتساب" to ("com.whatsapp" to "WhatsApp"),
        "whatsapp" to ("com.whatsapp" to "WhatsApp"),
        "تليجرام" to ("org.telegram.messenger" to "Telegram"),
        "انستا" to ("com.instagram.android" to "Instagram"),
        "فيس" to ("com.facebook.katana" to "Facebook"),
        "يوتيوب" to ("com.google.android.youtube" to "YouTube"),
        "الاعدادات" to ("com.android.settings" to "Settings"),
        "الإعدادات" to ("com.android.settings" to "Settings")
    )

    private val nameMap = mapOf(
        "احمد" to listOf("ahmed", "ahmad", "أحمد"),
        "محمد" to listOf("mohamed", "muhammad", "mohammed", "محمد"),
        "محمود" to listOf("mahmoud", "mahmood", "محمود"),
        "عمر" to listOf("omar", "amr", "عمر"),
        "علي" to listOf("ali", "على", "علي")
    )

    fun normalizeArabic(text: String): String {
        return text.lowercase()
            .replace("أ", "ا")
            .replace("إ", "ا")
            .replace("آ", "ا")
            .replace("ى", "ي")
            .replace("ة", "ه")
            .replace(Regex("[\\u064B-\\u065F]"), "")
            .trim()
    }

    fun expandNameCandidates(rawName: String): List<String> {
        val norm = normalizeArabic(rawName)
        val extra = nameMap[norm].orEmpty()
        return (listOf(rawName.trim(), norm) + extra).distinct()
    }

    fun plan(command: String): AgentPlan {
        val clean = command.trim()
        val norm = normalizeArabic(clean)

        val matchedApp = appAliases.entries.firstOrNull { (key, _) ->
            norm.contains(normalizeArabic(key))
        }?.value ?: ("com.whatsapp" to "WhatsApp")

        val pkg = matchedApp.first
        val label = matchedApp.second

        // محاولة استخراج: ابعت رساله لـ [اسم] [نص الرسالة]
        val msgMatch = Regex("(?:ابعت|ارسل|قول)\\s+(?:ل|الى|إلى)?\\s*([^\\s]+)\\s+(?:رساله|ان)?\\s*(.+)")
            .find(clean)

        if (msgMatch != null) {
            val rawContact = msgMatch.groupValues[1].trim()
            val body = msgMatch.groupValues[2].trim()
            val candidates = expandNameCandidates(rawContact).joinToString("|")

            return AgentPlan(
                packageName = pkg,
                appLabel = label,
                contactQuery = rawContact,
                messageBody = body,
                steps = listOf(
                    AgentStep("OPEN_APP", pkg, label),
                    AgentStep("SEARCH_CONTACT", "search_box", candidates),
                    AgentStep("OPEN_CHAT", "contact_result", candidates),
                    AgentStep("TYPE_MESSAGE", "message_input", body),
                    AgentStep("CLICK_SEND", "send_button", "")
                )
            )
        }

        return AgentPlan(
            packageName = pkg,
            appLabel = label,
            contactQuery = null,
            messageBody = null,
            steps = listOf(AgentStep("OPEN_APP", pkg, label))
        )
    }
}
