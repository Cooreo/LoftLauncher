package com.cooreo.loftlauncher.core.system

import com.cooreo.loftlauncher.core.model.Place
import java.net.URL
import javax.net.ssl.HttpsURLConnection
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.*

enum class Sky { SUN, CLOUD, FOG, RAIN, SNOW, STORM }
enum class Glaze { ICE, CONDENSATION, SHIMMER, CLEAR }

data class Weather(val temperature: Float, val sky: Sky, val daylight: Boolean) {
    val glaze get() = when {
        temperature < 0 -> Glaze.ICE
        temperature < 10 -> Glaze.CONDENSATION
        sky == Sky.SUN && daylight -> Glaze.SHIMMER
        else -> Glaze.CLEAR
    }
}

object OpenMeteo {
    suspend fun current(place: Place): Weather = withContext(Dispatchers.IO) {
        val endpoint = "https://api.open-meteo.com/v1/forecast?latitude=${place.latitude}&longitude=${place.longitude}" +
            "&current=temperature_2m,weather_code,is_day"
        val connection = URL(endpoint).openConnection() as HttpsURLConnection
        try {
            connection.connectTimeout = 6500
            connection.readTimeout = 9000
            connection.instanceFollowRedirects = false
            check(connection.responseCode == 200)
            connection.inputStream.bufferedReader().use { parse(it.readText()) }
        } finally { connection.disconnect() }
    }

    internal fun parse(text: String): Weather {
        val current = Json.parseToJsonElement(text).jsonObject.getValue("current").jsonObject
        val code = current.getValue("weather_code").jsonPrimitive.int
        val temperature = current.getValue("temperature_2m").jsonPrimitive.float
        require(temperature.isFinite())
        val sky = when (code) {
            0, 1 -> Sky.SUN
            45, 48 -> Sky.FOG
            in 71..77, 85, 86 -> Sky.SNOW
            in 51..67, in 80..82 -> Sky.RAIN
            in 95..99 -> Sky.STORM
            else -> Sky.CLOUD
        }
        return Weather(temperature, sky, current.getValue("is_day").jsonPrimitive.int == 1)
    }
}
