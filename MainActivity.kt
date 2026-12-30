package com.wowlappk.driver

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

private val workTypes = listOf("Bike", "Auto", "Parcel", "Cab")
private val cabTypes = listOf("Cab Economy", "Cab Premium", "Cab Priority", "Cab XL", "Intercity Cab Ride")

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
    val goLocationItems = remember { mutableStateListOf<String>().apply { addAll((prefs.getString("go_locations", "") ?: "").split(",").map { it.trim() }.filter { it.isNotBlank() }) } }
    val noGoLocationItems = remember { mutableStateListOf<String>().apply { addAll((prefs.getString("nogo_locations", "") ?: "").split(",").map { it.trim() }.filter { it.isNotBlank() }) } }
    val goLocationActive = remember { mutableStateMapOf<String, Boolean>().apply { goLocationItems.forEach { put(it, prefs.getBoolean("go_loc_$it", true)) } } }
    val noGoLocationActive = remember { mutableStateMapOf<String, Boolean>().apply { noGoLocationItems.forEach { put(it, prefs.getBoolean("nogo_loc_$it", true)) } } }
    var newGoLocation by remember { mutableStateOf("") }
    var newNoGoLocation by remember { mutableStateOf("") }
    var savedMessage by remember { mutableStateOf("") }

    Surface(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("WOW LAPPK", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
            Text("Driver settings • Starter version", style = MaterialTheme.typography.bodyMedium)
            if (!loggedIn) {
                Text("Driver Login", style = MaterialTheme.typography.titleLarge)
                OutlinedTextField(mobile, { mobile = it.filter(Char::isDigit).take(10) }, label = { Text("Mobile number") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                Text("यह अभी डेमो लॉगिन है। वास्तविक OTP के लिए SMS और backend जोड़ना होगा।", style = MaterialTheme.typography.bodySmall)
                Button(onClick = { if (mobile.length == 10) { loggedIn = true; prefs.edit().putString("mobile", mobile).putBoolean("logged_in", true).apply() } }, modifier = Modifier.fillMaxWidth(), enabled = mobile.length == 10) { Text("Continue") }
            } else {
                Text("Driver: $mobile", style = MaterialTheme.typography.titleMedium)
                Text("Select Your Work", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                workTypes.forEach { item ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(item, modifier = Modifier.weight(1f))
                        RadioButton(selected = work == item, onClick = { work = item })
                    }
                }
                if (work == "Cab") {
                    Text("Cab Categories", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                    cabTypes.forEach { item ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(item, modifier = Modifier.weight(1f))
                            Switch(checked = cabState[item] == true, onCheckedChange = { cabState[item] = it })
                        }
                    }
                }
                HorizontalDivider()
                Text("Ride Filter Settings", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(minKm, { minKm = it }, label = { Text("Min KM") }, modifier = Modifier.weight(1f))
                    OutlinedTextField(maxKm, { maxKm = it }, label = { Text("Max KM") }, modifier = Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(minFare, { minFare = it }, label = { Text("Min fare ₹") }, modifier = Modifier.weight(1f))
                    OutlinedTextField(maxFare, { maxFare = it }, label = { Text("Max fare ₹") }, modifier = Modifier.weight(1f))
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text("GO TO locations"); Switch(goEnabled, { goEnabled = it }) }
                LocationListEditor(
                    title = "Allowed locations",
                    locations = goLocationItems,
                    activeStates = goLocationActive,
                    newLocation = newGoLocation,
                    onNewLocationChange = { newGoLocation = it },
                    enabled = goEnabled,
                    onAdd = { val value = newGoLocation.trim(); if (value.isNotBlank() && goLocationItems.none { it.equals(value, true) }) { goLocationItems.add(value); goLocationActive[value] = true }; newGoLocation = "" },
                    onRemove = { goLocationItems.remove(it); goLocationActive.remove(it) }
                )
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text("DO NOT GO locations"); Switch(noGoEnabled, { noGoEnabled = it }) }
                LocationListEditor(
                    title = "Blocked locations",
                    locations = noGoLocationItems,
                    activeStates = noGoLocationActive,
                    newLocation = newNoGoLocation,
                    onNewLocationChange = { newNoGoLocation = it },
                    enabled = noGoEnabled,
                    onAdd = { val value = newNoGoLocation.trim(); if (value.isNotBlank() && noGoLocationItems.none { it.equals(value, true) }) { noGoLocationItems.add(value); noGoLocationActive[value] = true }; newNoGoLocation = "" },
                    onRemove = { noGoLocationItems.remove(it); noGoLocationActive.remove(it) }
                )
                HorizontalDivider()
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text("Auto Accept", style = MaterialTheme.typography.titleMedium); Switch(autoAccept, { autoAccept = it }) }
                Text("ध्यान दें: यह toggle अभी केवल सेटिंग सेव करता है। Ola/Uber/Rapido की राइड अपने आप स्वीकार नहीं करता। इसके लिए आधिकारिक API/अनुमति और backend चाहिए।", style = MaterialTheme.typography.bodySmall)
                Button(onClick = {
                    val e = prefs.edit().putString("work", work).putBoolean("auto_accept", autoAccept)
                        .putString("min_km", minKm).putString("max_km", maxKm).putString("min_fare", minFare).putString("max_fare", maxFare)
                        .putBoolean("go_enabled", goEnabled).putBoolean("nogo_enabled", noGoEnabled).putString("go_locations", goLocationItems.joinToString(", ")).putString("nogo_locations", noGoLocationItems.joinToString(", "))
                    cabTypes.forEach { e.putBoolean("cab_$it", cabState[it] == true) }
                    goLocationActive.forEach { (name, active) -> e.putBoolean("go_loc_$name", active) }
                    noGoLocationActive.forEach { (name, active) -> e.putBoolean("nogo_loc_$name", active) }
                    e.apply(); savedMessage = "Settings saved on this phone"
                }, modifier = Modifier.fillMaxWidth()) { Text("Save Settings") }
                if (savedMessage.isNotBlank()) Text(savedMessage, color = MaterialTheme.colorScheme.primary)
                OutlinedButton(onClick = { loggedIn = false; prefs.edit().putBoolean("logged_in", false).apply() }, modifier = Modifier.fillMaxWidth()) { Text("Logout") }
            }
            Text("WOW LAPPK • Prototype only", style = MaterialTheme.typography.labelSmall)
        }
    }
}


@Composable
private fun LocationListEditor(
    title: String,
    locations: List<String>,
    activeStates: MutableMap<String, Boolean>,
    newLocation: String,
    onNewLocationChange: (String) -> Unit,
    enabled: Boolean,
    onAdd: () -> Unit,
    onRemove: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
            value = newLocation,
            onValueChange = onNewLocationChange,
            label = { Text("Add $title") },
            placeholder = { Text("e.g. Delhi, Faridabad, Noida") },
            modifier = Modifier.fillMaxWidth(),
            enabled = enabled,
            singleLine = true
        )
        Button(onClick = onAdd, enabled = enabled && newLocation.isNotBlank(), modifier = Modifier.fillMaxWidth()) {
            Text("+ Add Location")
        }
        if (locations.isEmpty()) {
            Text("No locations added yet", style = MaterialTheme.typography.bodySmall)
        } else {
            locations.forEach { location ->
                val active = activeStates[location] ?: true
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(Modifier.weight(1f)) {
                        Text(location)
                        Text(if (active) "ON" else "OFF", style = MaterialTheme.typography.labelSmall, color = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(checked = active, onCheckedChange = { activeStates[location] = it }, enabled = enabled)
                    TextButton(onClick = { onRemove(location) }, enabled = enabled) { Text("Remove") }
                }
                HorizontalDivider()
            }
        }
    }
}
