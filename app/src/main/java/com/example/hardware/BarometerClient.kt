package com.example.hardware

import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Build
import android.os.CancellationSignal
import android.os.Looper
import androidx.core.content.ContextCompat
import com.example.data.model.PressureSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.util.concurrent.TimeUnit
import kotlin.coroutines.resume
import kotlin.math.roundToInt

data class PressureResult(
    val pressureHpa: Float,
    val source: PressureSource
)

/**
 * Privacy-first Hybrid Barometric Pressure reader:
 * 1) Checks built-in hardware Sensor.TYPE_PRESSURE (0 permissions, 0 network, 0 location).
 * 2) If unavailable AND user explicitly consented in Settings, performs a ONE-SHOT
 *    ACCESS_COARSE_LOCATION lookup, queries Open-Meteo (free/open, no API key),
 *    discards coordinates immediately in memory, and returns ONLY surface_pressure (hPa).
 */
class BarometerClient(private val context: Context) {

    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .build()

    fun hasHardwareBarometer(): Boolean {
        val sm = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager ?: return false
        return sm.getDefaultSensor(Sensor.TYPE_PRESSURE) != null
    }

    suspend fun readHardwareBarometer(): PressureResult? = withTimeoutOrNull(2500L) {
        val sm = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager ?: return@withTimeoutOrNull null
        val sensor = sm.getDefaultSensor(Sensor.TYPE_PRESSURE) ?: return@withTimeoutOrNull null
        suspendCancellableCoroutine { cont ->
            val listener = object : SensorEventListener {
                override fun onSensorChanged(event: SensorEvent?) {
                    val value = event?.values?.firstOrNull()
                    if (value != null && value in 800f..1100f) {
                        sm.unregisterListener(this)
                        val rounded = (value * 10f).roundToInt() / 10f
                        if (cont.isActive) cont.resume(PressureResult(rounded, PressureSource.SENSOR))
                    }
                }
                override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
            }
            sm.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_NORMAL)
            cont.invokeOnCancellation { sm.unregisterListener(listener) }
        }
    }

    fun hasCoarseLocationPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            android.Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }

    /**
     * Fetches sea-level barometric pressure once using coarse location.
     * Coordinates live only as transient local variables and are NEVER stored or logged.
     */
    suspend fun fetchOneShotOpenMeteoPressure(): Result<PressureResult> = withContext(Dispatchers.IO) {
        if (!hasCoarseLocationPermission()) {
            return@withContext Result.failure(SecurityException("Coarse location permission not granted."))
        }
        val location = getOneShotCoarseLocation()
            ?: return@withContext Result.failure(IllegalStateException("Unable to read rough area location right now."))

        // Transient local coordinates used strictly for this single request, then discarded.
        val lat = "%.2f".format(location.latitude) // rounded ~1km extra privacy buffer
        val lon = "%.2f".format(location.longitude)
        val url = "https://api.open-meteo.com/v1/forecast?latitude=$lat&longitude=$lon&current=surface_pressure"

        runCatching {
            val request = Request.Builder().url(url).get().build()
            httpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) error("HTTP ${response.code}")
                val body = response.body?.string() ?: error("Empty response")
                val json = JSONObject(body)
                val pressure = json.getJSONObject("current").getDouble("surface_pressure").toFloat()
                if (pressure !in 800f..1100f) error("Unexpected pressure reading")
                val rounded = (pressure * 10f).roundToInt() / 10f
                PressureResult(rounded, PressureSource.OPEN_METEO)
            }
        }
    }

    @SuppressLint("MissingPermission")
    private suspend fun getOneShotCoarseLocation(): Location? = withTimeoutOrNull(7000L) {
        val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return@withTimeoutOrNull null
        val provider = when {
            lm.isProviderEnabled(LocationManager.NETWORK_PROVIDER) -> LocationManager.NETWORK_PROVIDER
            lm.isProviderEnabled(LocationManager.PASSIVE_PROVIDER) -> LocationManager.PASSIVE_PROVIDER
            else -> return@withTimeoutOrNull null
        }

        val lastKnown = runCatching { lm.getLastKnownLocation(provider) }.getOrNull()
        val freshEnough = lastKnown != null && (System.currentTimeMillis() - lastKnown.time) < 30 * 60 * 1000L
        if (freshEnough) return@withTimeoutOrNull lastKnown

        suspendCancellableCoroutine { cont ->
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                val signal = CancellationSignal()
                cont.invokeOnCancellation { signal.cancel() }
                runCatching {
                    lm.getCurrentLocation(
                        provider,
                        signal,
                        ContextCompat.getMainExecutor(context)
                    ) { loc -> if (cont.isActive) cont.resume(loc ?: lastKnown) }
                }.onFailure { if (cont.isActive) cont.resume(lastKnown) }
            } else {
                val listener = object : LocationListener {
                    override fun onLocationChanged(location: Location) {
                        lm.removeUpdates(this)
                        if (cont.isActive) cont.resume(location)
                    }
                    @Deprecated("Deprecated in Java")
                    override fun onStatusChanged(provider: String?, status: Int, extras: android.os.Bundle?) = Unit
                }
                cont.invokeOnCancellation { lm.removeUpdates(listener) }
                runCatching {
                    lm.requestSingleUpdate(provider, listener, Looper.getMainLooper())
                }.onFailure { if (cont.isActive) cont.resume(lastKnown) }
            }
        }
    }
}
