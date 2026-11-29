package np.paisabolyo
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import android.speech.tts.TextToSpeech
import java.util.Locale

class PaymentNotificationListener : NotificationListenerService() {
    private var tts: TextToSpeech? = null
    override fun onCreate() {
        super.onCreate()
        tts = TextToSpeech(this) { status -> if (status == TextToSpeech.SUCCESS) tts?.language = Locale("ne", "NP") }
    }
    override fun onNotificationPosted(sbn: StatusBarNotification) {
        val e = sbn.notification.extras
        val title = e.getCharSequence("android.title")?.toString().orEmpty()
        val body = e.getCharSequence("android.text")?.toString().orEmpty()
        val combined = "$title $body"
        val pkg = sbn.packageName.lowercase()
        val source = when {
            pkg.contains("esewa") || combined.contains("esewa", true) -> "eSewa"
            pkg.contains("khalti") || combined.contains("khalti", true) -> "Khalti"
            pkg.contains("ime") || combined.contains("ime pay", true) -> "IME Pay"
            combined.contains("fonepay", true) -> "Fonepay"
            combined.contains("bank", true) || combined.contains("credited", true) -> "Bank SMS"
            else -> "Other"
        }
        val positive = listOf("received", "credited", "payment successful", "payment received", "जम्मा", "प्राप्त", "सफल").any { combined.contains(it, true) }
        if (!positive) return
        val regex = Regex("""(?i)(?:NPR|Rs\.?|रु\.?|रू)\s*([0-9०-९][0-9०-९,]*(?:\.[0-9०-९]{1,2})?)|([0-9०-९][0-9०-९,]*(?:\.[0-9०-९]{1,2})?)\s*(?:NPR|रुपैयाँ|रु)""")
        val amount = regex.find(combined)?.let { m ->
            (m.groupValues[1].ifBlank { m.groupValues[2] }).toEnglishDigits().replace(",", "").toDoubleOrNull()
        } ?: return
        val fingerprint = "${sbn.packageName}:${sbn.postTime}:$combined".hashCode().toString()
        if (PaymentStore(this).add(source, amount, false, fingerprint)) {
            tts?.speak("${amount.toLong().toNepaliDigits()} रुपैयाँ प्राप्त भयो।", TextToSpeech.QUEUE_ADD, null, fingerprint)
        }
    }
    override fun onDestroy() { tts?.stop(); tts?.shutdown(); super.onDestroy() }
}
private fun String.toEnglishDigits(): String {
    val n = "०१२३४५६७८९"
    return map { ch -> val i = n.indexOf(ch); if (i >= 0) ('0'.code + i).toChar() else ch }.joinToString("")
}
private fun Long.toNepaliDigits(): String {
    val n = "०१२३४५६७८९"
    return toString().map { n[it.digitToInt()] }.joinToString("")
}
