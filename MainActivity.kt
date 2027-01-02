package com.wowlappk.driver

import android.os.Bundle\nimport android.graphics.Color as AndroidColor
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*\nimport androidx.compose.ui.graphics.Color\nimport androidx.compose.ui.layout.ContentScale\nimport coil.compose.AsyncImage\nimport com.google.firebase.firestore.FirebaseFirestore
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

private val workTypes = listOf("Bike", "Auto", "Parcel", "Cab")
private val cabTypes = listOf("Cab Economy", "Cab Premium", "Cab Priority", "Cab XL", "Intercity Cab Ride")

private data class LocationItem(val name: String, val enabled: Boolean)


private fun tr(lang: String, value: String): String {
    if (lang == "en") return value
    val hi = mapOf(
        "Driver settings • Starter version" to "ड्राइवर सेटिंग • शुरुआती संस्करण",
        "Driver Login" to "ड्राइवर लॉगिन", "Mobile number" to "मोबाइल नंबर",
        "यह अभी डेमो लॉगिन है। वास्तविक OTP के लिए SMS और backend जोड़ना होगा।" to "यह डेमो लॉगिन है। असली OTP के लिए SMS और सर्वर जोड़ना होगा।",
        "Continue" to "आगे बढ़ें", "Driver" to "ड्राइवर", "Select Your Work" to "अपना काम चुनें",
        "Bike" to "बाइक", "Auto" to "ऑटो", "Parcel" to "पार्सल", "Cab" to "कैब",
        "Cab Categories" to "कैब की श्रेणियाँ", "Cab Economy" to "इकोनॉमी कैब", "Cab Premium" to "प्रीमियम कैब",
        "Cab Priority" to "प्रायोरिटी कैब", "Cab XL" to "XL कैब", "Intercity Cab Ride" to "दूसरे शहर की कैब",
        "Ride Filter Settings" to "राइड फ़िल्टर सेटिंग", "Min KM" to "कम से कम KM", "Max KM" to "अधिकतम KM",
        "Min fare ₹" to "कम से कम किराया ₹", "Max fare ₹" to "अधिकतम किराया ₹",
        "Pickup yahan se nahi / Pick-up areas" to "यहाँ से पिकअप नहीं",
        "Jin areas se pickup nahi chahiye, unhe add karke ON karein." to "जहाँ से पिकअप नहीं चाहिए, वे इलाके जोड़कर चालू करें।",
        "Area add karo" to "इलाका जोड़ें", "Drop Location / Drop areas" to "यहाँ ड्रॉप नहीं",
        "Har drop district ko alag ON/OFF karein." to "हर ड्रॉप जिले को अलग चालू या बंद करें।",
        "GO TO – जहाँ जाना है" to "GO TO – जहाँ जाना है",
        "Sirf ON ki hui locations aapki preferred destinations hain." to "चालू किए गए इलाके आपकी पसंदीदा मंज़िल हैं।",
        "Add area" to "इलाका जोड़ें", "DO NOT GO – जहाँ नहीं जाना है" to "DO NOT GO – जहाँ नहीं जाना है",
        "ON ki hui locations blocked rahengi. Har district ka switch alag hai." to "चालू किए गए इलाके ब्लॉक रहेंगे। हर जिले का स्विच अलग है।",
        "Auto Accept" to "अपने आप राइड स्वीकार करें",
        "ध्यान दें: यह prototype pickup, drop, GO TO और DO NOT GO locations की settings इस फोन में सेव करता है। यह Ola/Uber/Rapido की राइड अपने आप स्वीकार नहीं करता। वास्तविक auto-accept के लिए आधिकारिक API/अनुमति और backend चाहिए।" to "ध्यान दें: यह ऐप पिकअप, ड्रॉप, GO TO और DO NOT GO की सेटिंग इस फोन में सेव करता है। यह Ola/Uber/Rapido की राइड अपने आप स्वीकार नहीं करता। इसके लिए आधिकारिक अनुमति और सर्वर चाहिए।",
        "Save Settings" to "सेटिंग सेव करें", "Settings saved on this phone" to "सेटिंग इस फोन में सेव हो गई",
        "Logout" to "लॉगआउट", "Prototype only" to "सिर्फ शुरुआती नमूना", "ON" to "चालू",
        "Abhi koi area add nahi hai." to "अभी कोई इलाका नहीं जोड़ा गया है।", "Delete" to "हटाएँ",
        "District / Area add karein" to "जिला / इलाका जोड़ें", "Jaise Delhi, Noida, Ghaziabad" to "जैसे दिल्ली, नोएडा, गाजियाबाद",
        "Area ka naam likhein" to "इलाके का नाम लिखें", "Add" to "जोड़ें", "Cancel" to "रद्द करें",
        "Language / भाषा" to "भाषा / Language"
    )
    return hi[value] ?: value
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MaterialTheme { WowApp() } }
    }
}

@Composable
private fun WowApp() {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("wow_lappk", 0) }
    var remoteLogo by remember { mutableStateOf("") }
    var remoteWallpaper by remember { mutableStateOf("") }
    var remoteTheme by remember { mutableStateOf("#1565C0") }
    DisposableEffect(Unit) {
        val registration = FirebaseFirestore.getInstance()
            .collection("app_settings").document("global")
            .addSnapshotListener { snapshot, error ->
                if (error == null && snapshot != null && snapshot.exists()) {
                    remoteLogo = snapshot.getString("logoUrl").orEmpty().takeIf { it != "none" }.orEmpty()
                    remoteWallpaper = snapshot.getString("wallpaperUrl").orEmpty().takeIf { it != "none" }.orEmpty()
                    remoteTheme = snapshot.getString("themeColor")?.takeIf { it.matches(Regex("#[0-9A-Fa-f]{6}")) } ?: "#1565C0"
                }
            }
        onDispose { registration.remove() }
    }
    val themeColor = remember(remoteTheme) {
        try { Color(AndroidColor.parseColor(remoteTheme)) } catch (_: Exception) { Color(0xFF1565C0) }
    }
    var language by remember { mutableStateOf(prefs.getString("language", "hi") ?: "hi") }
    var mobile by remember { mutableStateOf(prefs.getString("mobile", "") ?: "") }
    var loggedIn by remember { mutableStateOf(prefs.getBoolean("logged_in", false)) }
    var work by remember { mutableStateOf(prefs.getString("work", "Cab") ?: "Cab") }
    val cabState = remember { mutableStateMapOf<String, Boolean>() }
    cabTypes.forEach { type -> if (!cabState.containsKey(type)) cabState[type] = prefs.getBoolean("cab_$type", type == "Cab Economy") }
    var autoAccept by remember { mutableStateOf(prefs.getBoolean("auto_accept", false)) }
    var minKm by remember { mutableStateOf(prefs.getString("min_km", "") ?: "") }
    var maxKm by remember { mutableStateOf(prefs.getString("max_km", "") ?: "") }
    var minFare by remember { mutableStateOf(prefs.getString("min_fare", "") ?: "") }
    var maxFare by remember { mutableStateOf(prefs.getString("max_fare", "") ?: "") }
    var goEnabled by remember { mutableStateOf(prefs.getBoolean("go_enabled", false)) }
    var noGoEnabled by remember { mutableStateOf(prefs.getBoolean("nogo_enabled", false)) }
    var goLocations by remember { mutableStateOf(prefs.getString("go_locations", "") ?: "") }
    var noGoLocations by remember { mutableStateOf(prefs.getString("nogo_locations", "") ?: "") }

    fun readLocationList(key: String): List<LocationItem> = (prefs.getString(key, "") ?: "")
        .split("\n").filter { it.isNotBlank() }.mapNotNull { row ->
            val parts = row.split("|", limit = 2)
            if (parts.isEmpty() || parts[0].isBlank()) null
            else LocationItem(parts[0], parts.getOrNull(1) != "0")
        }
    val pickupLocations = remember { mutableStateListOf<LocationItem>().apply { addAll(readLocationList("pickup_items")) } }
    val dropLocations = remember { mutableStateListOf<LocationItem>().apply { addAll(readLocationList("drop_items")) } }
    val allowedLocations = remember { mutableStateListOf<LocationItem>().apply { addAll(readLocationList("allowed_items")) } }
    val blockedLocations = remember { mutableStateListOf<LocationItem>().apply { addAll(readLocationList("blocked_items")) } }
    var pickupDraft by remember { mutableStateOf("") }
    var dropDraft by remember { mutableStateOf("") }
    var allowedDraft by remember { mutableStateOf("") }
    var blockedDraft by remember { mutableStateOf("") }
    var savedMessage by remember { mutableStateOf("") }

    fun saveLocationItems(key: String, items: List<LocationItem>) {
        prefs.edit().putString(key, items.joinToString("\n") { "${it.name}|${if (it.enabled) 1 else 0}" }).apply()
    }

    Surface(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            if (remoteWallpaper.isNotBlank()) {
                AsyncImage(model = remoteWallpaper, contentDescription = "WOW LAPPK wallpaper",
                    modifier = Modifier.fillMaxWidth().height(150.dp), contentScale = ContentScale.Crop)
            }
            if (remoteLogo.isNotBlank()) {
                AsyncImage(model = remoteLogo, contentDescription = "WOW LAPPK logo",
                    modifier = Modifier.size(104.dp), contentScale = ContentScale.Fit)
            }
            Text(tr(language, "WOW LAPPK"), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = themeColor)
            Text(tr(language, "Driver settings • Starter version"), style = MaterialTheme.typography.bodyMedium)
            Text(tr(language, "Language / भाषा"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                FilterChip(selected = language == "hi", onClick = { language = "hi"; prefs.edit().putString("language", "hi").apply() }, label = { Text("हिंदी") })
                FilterChip(selected = language == "en", onClick = { language = "en"; prefs.edit().putString("language", "en").apply() }, label = { Text("English") })
            }
            if (!loggedIn) {
                Text(tr(language, "Driver Login"), style = MaterialTheme.typography.titleLarge)
                OutlinedTextField(mobile, { mobile = it.filter(Char::isDigit).take(10) }, label = { Text(tr(language, "Mobile number")) }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Text(tr(language, "यह अभी डेमो लॉगिन है। वास्तविक OTP के लिए SMS और backend जोड़ना होगा।"), style = MaterialTheme.typography.bodySmall)
                Button(onClick = { if (mobile.length == 10) { loggedIn = true; prefs.edit().putString("mobile", mobile).putBoolean("logged_in", true).apply() } }, modifier = Modifier.fillMaxWidth(), enabled = mobile.length == 10) { Text(tr(language, "Continue")) }
            } else {
                Text("${tr(language, "Driver")}: $mobile", style = MaterialTheme.typography.titleMedium)
                Text(tr(language, "Select Your Work"), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                workTypes.forEach { item ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(tr(language, item), modifier = Modifier.weight(1f))
                        RadioButton(selected = work == item, onClick = { work = item })
                    }
                }
                if (work == "Cab") {
                    Text(tr(language, "Cab Categories"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    cabTypes.forEach { item ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(tr(language, item), modifier = Modifier.weight(1f))
                            Switch(checked = cabState[item] == true, onCheckedChange = { cabState[item] = it })
                        }
                    }
                }
                HorizontalDivider()
                Text(tr(language, "Ride Filter Settings"), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(minKm, { minKm = it }, label = { Text(tr(language, "Min KM")) }, modifier = Modifier.weight(1f))
                    OutlinedTextField(maxKm, { maxKm = it }, label = { Text(tr(language, "Max KM")) }, modifier = Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(minFare, { minFare = it }, label = { Text(tr(language, "Min fare ₹")) }, modifier = Modifier.weight(1f))
                    OutlinedTextField(maxFare, { maxFare = it }, label = { Text(tr(language, "Max fare ₹")) }, modifier = Modifier.weight(1f))
                }
                HorizontalDivider()
                LocationManagerSection(
                    language = language,
                    title = "Pickup yahan se nahi / Pick-up areas",
                    hint = "Jin areas se pickup nahi chahiye, unhe add karke ON karein.",
                    addLabel = "Area add karo",
                    items = pickupLocations,
                    onItemsChanged = { saveLocationItems("pickup_items", pickupLocations) }
                )
                LocationManagerSection(
                    language = language,
                    title = "Drop Location / Drop areas",
                    hint = "Har drop district ko alag ON/OFF karein.",
                    addLabel = "Area add karo",
                    items = dropLocations,
                    onItemsChanged = { saveLocationItems("drop_items", dropLocations) }
                )
                LocationManagerSection(
                    language = language,
                    title = "GO TO – जहाँ जाना है",
                    hint = "Sirf ON ki hui locations aapki preferred destinations hain.",
                    addLabel = "Add area",
                    items = allowedLocations,
                    onItemsChanged = { saveLocationItems("allowed_items", allowedLocations) }
                )
                LocationManagerSection(
                    language = language,
                    title = "DO NOT GO – जहाँ नहीं जाना है",
                    hint = "ON ki hui locations blocked rahengi. Har district ka switch alag hai.",
                    addLabel = "Area add karo",
                    items = blockedLocations,
                    onItemsChanged = { saveLocationItems("blocked_items", blockedLocations) }
                )
                HorizontalDivider()
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text(tr(language, "Auto Accept"), style = MaterialTheme.typography.titleMedium); Switch(autoAccept, { autoAccept = it }) }
                Text(tr(language, "ध्यान दें: यह prototype pickup, drop, GO TO और DO NOT GO locations की settings इस फोन में सेव करता है। यह Ola/Uber/Rapido की राइड अपने आप स्वीकार नहीं करता। वास्तविक auto-accept के लिए आधिकारिक API/अनुमति और backend चाहिए।"), style = MaterialTheme.typography.bodySmall)
                Button(onClick = {
                    val e = prefs.edit().putString("work", work).putBoolean("auto_accept", autoAccept)
                        .putString("min_km", minKm).putString("max_km", maxKm).putString("min_fare", minFare).putString("max_fare", maxFare)
                        .putBoolean("go_enabled", goEnabled).putBoolean("nogo_enabled", noGoEnabled).putString("go_locations", goLocations).putString("nogo_locations", noGoLocations)
                    cabTypes.forEach { e.putBoolean("cab_$it", cabState[it] == true) }
                    e.apply(); saveLocationItems("pickup_items", pickupLocations); saveLocationItems("drop_items", dropLocations)
                    saveLocationItems("allowed_items", allowedLocations); saveLocationItems("blocked_items", blockedLocations)
                    savedMessage = "Settings saved on this phone"
                }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = themeColor)) { Text(tr(language, "Save Settings")) }
                if (savedMessage.isNotBlank()) Text(savedMessage, color = MaterialTheme.colorScheme.primary)
                OutlinedButton(onClick = { loggedIn = false; prefs.edit().putBoolean("logged_in", false).apply() }, modifier = Modifier.fillMaxWidth()) { Text(tr(language, "Logout")) }
            }
            Text("WOW LAPPK • ${tr(language, "Prototype only")}", style = MaterialTheme.typography.labelSmall)
            Text("Design settings Admin App से online sync होते हैं।", style = MaterialTheme.typography.bodySmall)
        }
    }
}


@Composable
private fun LocationManagerSection(
    language: String,
    title: String,
    hint: String,
    addLabel: String,
    items: androidx.compose.runtime.snapshots.SnapshotStateList<LocationItem>,
    onItemsChanged: () -> Unit
) {
    var showAdd by remember { mutableStateOf(false) }
    var draft by remember { mutableStateOf("") }
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        HorizontalDivider()
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(tr(language, title), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
            Text("${items.count { it.enabled }} ${tr(language, "ON")}", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
        }
        Text(tr(language, hint), style = MaterialTheme.typography.bodySmall)
        if (items.isEmpty()) Text(tr(language, "Abhi koi area add nahi hai."), style = MaterialTheme.typography.bodyMedium)
        items.forEachIndexed { index, item ->
            Card(
                colors = CardDefaults.cardColors(containerColor = if (item.enabled) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 6.dp), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                    Text(tr(language, "📍  ${item.name}"), modifier = Modifier.weight(1f), fontWeight = if (item.enabled) FontWeight.SemiBold else FontWeight.Normal)
                    TextButton(onClick = { items.removeAt(index); onItemsChanged() }) { Text(tr(language, "Delete")) }
                    Switch(checked = item.enabled, onCheckedChange = { enabled -> items[index] = item.copy(enabled = enabled); onItemsChanged() })
                }
            }
        }
        OutlinedButton(onClick = { draft = ""; showAdd = true }, modifier = Modifier.fillMaxWidth()) {
            Text("＋  $addLabel")
        }
    }
    if (showAdd) {
        AlertDialog(
            onDismissRequest = { showAdd = false },
            title = { Text(tr(language, "District / Area add karein")) },
            text = {
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    label = { Text(tr(language, "Jaise Delhi, Noida, Ghaziabad")) },
                    placeholder = { Text(tr(language, "Area ka naam likhein")) },
                    singleLine = true
                )
            },
            confirmButton = {
                Button(onClick = {
                    val name = draft.trim()
                    if (name.isNotEmpty() && items.none { it.name.equals(name, ignoreCase = true) }) {
                        items.add(LocationItem(name, true))
                        onItemsChanged()
                        showAdd = false
                    }
                }, enabled = draft.trim().isNotEmpty()) { Text(tr(language, "Add")) }
            },
            dismissButton = { TextButton(onClick = { showAdd = false }) { Text(tr(language, "Cancel")) } }
        )
    }
}
