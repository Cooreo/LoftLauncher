package com.cooreo.loftlauncher.feature.furniture.window

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.cooreo.loftlauncher.core.designsystem.*
import com.cooreo.loftlauncher.core.model.Place
import com.cooreo.loftlauncher.core.system.LocalWeather
import com.cooreo.loftlauncher.feature.furniture.common.PanelScope
import kotlin.math.roundToInt

@Composable
internal fun PanelScope.WindowPanel() {
    val sky = LocalWeather.current
    var edit by remember { mutableStateOf(false) }
    if (edit) WeatherLocation(config.place, { edit = false }) { place -> app.save { it.copy(place = place) } }
    else Apps(when {
        config.place == null -> "Set a place to bring live weather to every window."
        sky == null -> "No live reading yet. Check your connection or location."
        else -> "${sky.temperature.roundToInt()}°C · ${sky.sky.name.lowercase()} · Weather by Open-Meteo"
    }) { Pill("Weather location") { edit = true } }
}

@Composable
fun WeatherLocation(place: Place?, close: () -> Unit, save: (Place?) -> Unit) {
    var latitude by remember { mutableStateOf(place?.latitude?.toString().orEmpty()) }
    var longitude by remember { mutableStateOf(place?.longitude?.toString().orEmpty()) }
    FloatingPanel("Weather location", close) {
        Caption("Enter approximate city coordinates. Only these values go to Open-Meteo, every 30 minutes while Loft is active. No device location access.")
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(latitude, { latitude = it.take(16) }, Modifier.weight(1f), label = { Text("Latitude") }, singleLine = true)
            OutlinedTextField(longitude, { longitude = it.take(16) }, Modifier.weight(1f), label = { Text("Longitude") }, singleLine = true)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            val lat = latitude.replace(',', '.').toDoubleOrNull() ?: Double.NaN
            val lon = longitude.replace(',', '.').toDoubleOrNull() ?: Double.NaN
            Pill("Save", true, enabled = lat in -90.0..90.0 && lon in -180.0..180.0) { save(Place(lat,lon)); close() }
            if (place != null) Pill("Turn off") { save(null); close() }
        }
    }
}
