package np.paisabolyo
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.speech.tts.TextToSpeech
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : ComponentActivity() {
    private lateinit var store: PaymentStore
    private var tts: TextToSpeech? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        store = PaymentStore(this)
        tts = TextToSpeech(this) { if (it == TextToSpeech.SUCCESS) tts?.language = Locale("ne", "NP") }
        setContent {
            PaisaBolyoScreen(
                onEnable = { startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS)) },
                onDemo = { source, amount ->
                    store.add(source, amount, true)
                    tts?.speak("${amount.toLong().toNepaliDigits()} रुपैयाँ प्राप्त भयो।", TextToSpeech.QUEUE_FLUSH, null, "demo-${System.currentTimeMillis()}")
                },
                onTestVoice = { tts?.speak("पाँच सय रुपैयाँ प्राप्त भयो।", TextToSpeech.QUEUE_FLUSH, null, "test-voice") },
                onRefresh = { store.all() }, onClearDemo = { store.clearDemo() }
            )
        }
    }
    override fun onDestroy() { tts?.shutdown(); super.onDestroy() }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaisaBolyoScreen(onEnable: () -> Unit, onDemo: (String, Double) -> Unit, onTestVoice: () -> Unit, onRefresh: () -> List<Payment>, onClearDemo: () -> Unit) {
    var payments by remember { mutableStateOf(onRefresh()) }
    var period by remember { mutableStateOf("आज") }
    var showDemo by remember { mutableStateOf(false) }
    var source by remember { mutableStateOf("eSewa") }
    var amount by remember { mutableStateOf("500") }
    val now = Calendar.getInstance()
    val filtered = payments.filter {
        val c = Calendar.getInstance().apply { timeInMillis = it.created }
        when (period) {
            "आज" -> c.get(Calendar.YEAR) == now.get(Calendar.YEAR) && c.get(Calendar.DAY_OF_YEAR) == now.get(Calendar.DAY_OF_YEAR)
            "हप्ता" -> c.get(Calendar.YEAR) == now.get(Calendar.YEAR) && c.get(Calendar.WEEK_OF_YEAR) == now.get(Calendar.WEEK_OF_YEAR)
            else -> c.get(Calendar.YEAR) == now.get(Calendar.YEAR) && c.get(Calendar.MONTH) == now.get(Calendar.MONTH)
        }
    }
    val total = filtered.sumOf { it.amount }
    MaterialTheme {
        Scaffold(topBar = { TopAppBar(title = { Text("🇳🇵 Paisa Bolyo") }) }) { pad ->
            LazyColumn(Modifier.fillMaxSize().padding(pad).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                        Column(Modifier.fillMaxWidth().padding(18.dp)) {
                            Text("कुल प्राप्त रकम", style = MaterialTheme.typography.titleMedium)
                            Text("रु ${total.toLong().toNepaliDigits()}", style = MaterialTheme.typography.headlineLarge)
                            Text("${filtered.size} transactions")
                        }
                    }
                }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("आज", "हप्ता", "महिना").forEach { label ->
                            FilterChip(selected = period == label, onClick = { period = label }, label = { Text(label) })
                        }
                    }
                }
                item {
                    Button(onClick = onEnable, modifier = Modifier.fillMaxWidth()) { Text("Enable notification access") }
                    Text("Allow Paisa Bolyo to read payment notifications in Android Settings.", style = MaterialTheme.typography.bodySmall)
                }
                item {
                    OutlinedButton(onClick = onTestVoice, modifier = Modifier.fillMaxWidth()) { Text("Test Nepali voice 🔊") }
                    OutlinedButton(onClick = { showDemo = true }, modifier = Modifier.fillMaxWidth()) { Text("＋ Add demo payment") }
                    TextButton(onClick = { onClearDemo(); payments = onRefresh() }) { Text("Clear demo transactions") }
                }
                item { Text("Transaction history", style = MaterialTheme.typography.titleLarge) }
                if (filtered.isEmpty()) item { Text("No payments in this period yet. Try a demo payment.") }
                items(filtered) { p ->
                    Card {
                        Row(Modifier.fillMaxWidth().padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column(Modifier.weight(1f)) {
                                Text(p.source, style = MaterialTheme.typography.titleMedium)
                                Text(SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()).format(Date(p.created)), style = MaterialTheme.typography.bodySmall)
                                if (p.demo) Text("DEMO", color = MaterialTheme.colorScheme.tertiary, style = MaterialTheme.typography.labelSmall)
                            }
                            Text("+ रु ${p.amount.toLong().toNepaliDigits()}", color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
            if (showDemo) AlertDialog(
                onDismissRequest = { showDemo = false }, title = { Text("Test payment") },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("eSewa", "Khalti", "IME Pay", "Bank SMS", "Other").forEach {
                            Row { RadioButton(selected = source == it, onClick = { source = it }); Text(it, modifier = Modifier.padding(top = 12.dp)) }
                        }
                        OutlinedTextField(value = amount, onValueChange = { amount = it.filter { ch -> ch.isDigit() }.take(8) }, label = { Text("Amount (NPR)") })
                    }
                },
                confirmButton = { TextButton(onClick = {
                    amount.toDoubleOrNull()?.let { if (it > 0) onDemo(source, it) }
                    showDemo = false; payments = onRefresh()
                }) { Text("Add & speak") } },
                dismissButton = { TextButton(onClick = { showDemo = false }) { Text("Cancel") } }
            )
        }
    }
}
private fun Long.toNepaliDigits(): String {
    val n = "०१२३४५६७८९"
    return toString().map { n[it.digitToInt()] }.joinToString("")
}
