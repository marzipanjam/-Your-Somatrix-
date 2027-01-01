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
import androidx.core.location.LocationManagerCompat
import com.example.data.model.PressureSource
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import okhttp3.Call
import okhttp3.Callback
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import org.json.JSONObject
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.util.Locale
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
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
 *    discards coordinates immediately in memory, and returns ONLY barometric pressure (hPa).
 */
class BarometerClient(private val context: Context) {

    private val httpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(10, TimeUnit.SECONDS)
            .build()
    }

    fun hasHardwareBarometer(): Boolean = runCatching {
        val sm = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager ?: return false
        sm.getDefaultSensor(Sensor.TYPE_PRESSURE) != null
    }.getOrDefault(false)

    suspend fun readHardwareBarometer(): PressureResult? = withTimeoutOrNull(2500L) {
        val sm = runCatching {
            context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        }.getOrNull() ?: return@withTimeoutOrNull null
        val sensor = runCatching {
            sm.getDefaultSensor(Sensor.TYPE_PRESSURE)
        }.getOrNull() ?: return@withTimeoutOrNull null

        suspendCancellableCoroutine { cont ->
            val resumed = AtomicBoolean(false)
            val listener = object : SensorEventListener {
                override fun onSensorChanged(event: SensorEvent?) {
                    val value = event?.values?.firstOrNull()
                    if (value != null && value.isFinite() && value in MIN_PRESSURE_HPA..MAX_PRESSURE_HPA) {
                        if (resumed.compareAndSet(false, true)) {
                            runCatching { sm.unregisterListener(this) }
                            val rounded = (value * 10f).roundToInt() / 10f
                            if (cont.isActive) cont.resume(PressureResult(rounded, PressureSource.SENSOR))
                        }
                    }
                }

                override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
            }

            cont.invokeOnCancellation {
                runCatching { sm.unregisterListener(listener) }
            }

            val registered = runCatching {
                sm.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_NORMAL)
            }.getOrDefault(false)

            if (!registered && resumed.compareAndSet(false, true)) {
                runCatching { sm.unregisterListener(listener) }
                if (cont.isActive) cont.resume(null)
            }
        }
    }

    fun hasCoarseLocationPermission(): Boolean = runCatching {
        ContextCompat.checkSelfPermission(
            context,
            android.Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }.getOrDefault(false)

    /**
     * Fetches barometric pressure once using coarse location.
     * Coordinates live only as transient local variables and are NEVER stored or logged.
     */
    suspend fun fetchOneShotOpenMeteoPressure(): Result<PressureResult> = withContext(Dispatchers.IO) {
        try {
            if (!hasCoarseLocationPermission()) {
                return@withContext Result.failure(
                    SecurityException("Coarse location permission not granted. Enable it in System settings.")
                )
            }

            val lm = runCatching {
                context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
            }.getOrNull() ?: return@withContext Result.failure(
                IllegalStateException("Location service is unavailable on this device.")
            )

            val locationEnabled = runCatching { LocationManagerCompat.isLocationEnabled(lm) }.getOrDefault(true)
            if (!locationEnabled) {
                return@withContext Result.failure(
                    IllegalStateException("Device Location is turned off. Turn it on briefly to read pressure, or enter hPa manually.")
                )
            }

            val location = getOneShotCoarseLocation(lm)
                ?: return@withContext Result.failure(
                    IllegalStateException("Unable to read rough area location right now. Enter hPa manually.")
                )

            if (!location.latitude.isFinite() || !location.longitude.isFinite()) {
                return@withContext Result.failure(
                    IllegalStateException("Location returned invalid coordinates. Enter hPa manually.")
                )
            }

            // Transient local coordinates rounded (~1 km privacy buffer) with Locale.US decimal dot.
            val url = buildOpenMeteoUrl(location.latitude, location.longitude)
            val request = Request.Builder()
                .url(url)
                .header("User-Agent", "Somatrix/1.0 (offline chronic illness tracker)")
                .get()
                .build()

            val pressure = executePressureRequest(request)
                ?: return@withContext Result.failure(
                    IllegalStateException("Weather service returned no valid pressure reading.")
                )

            Result.success(PressureResult(pressure, PressureSource.OPEN_METEO))
        } catch (ce: CancellationException) {
            throw ce
        } catch (_: UnknownHostException) {
            Result.failure(IOException("No internet connection for pressure lookup. Enter hPa manually."))
        } catch (_: SocketTimeoutException) {
            Result.failure(IOException("Pressure lookup timed out. Try again or enter hPa manually."))
        } catch (err: IOException) {
            Result.failure(IOException(err.message ?: "Network error during pressure lookup. Enter hPa manually."))
        } catch (err: Throwable) {
            Result.failure(IllegalStateException(err.message ?: "Pressure lookup failed. Enter hPa manually."))
        }
    }

    private suspend fun executePressureRequest(request: Request): Float? = suspendCancellableCoroutine { cont ->
        val call = httpClient.newCall(request)
        val resumed = AtomicBoolean(false)

        cont.invokeOnCancellation {
            runCatching { call.cancel() }
        }

        call.enqueue(object : Callback {
            override fun onFailure(call: Call, e: IOException) {
                if (resumed.compareAndSet(false, true) && cont.isActive) {
                    cont.resumeWith(Result.failure(e))
                }
            }

            override fun onResponse(call: Call, response: Response) {
                val result = try {
                    response.use { res ->
                        if (!res.isSuccessful) {
                            Result.failure(IOException("Weather service returned HTTP ${res.code}."))
                        } else {
                            val body = res.body?.string().orEmpty()
                            val parsed = parseOpenMeteoPressureJson(body)
                            if (parsed != null) Result.success(parsed)
                            else Result.failure(IllegalStateException("Unexpected pressure response from weather service."))
                        }
                    }
                } catch (t: Throwable) {
                    Result.failure(t)
                }

                if (resumed.compareAndSet(false, true) && cont.isActive) {
                    cont.resumeWith(result)
                }
            }
        })
    }

    private fun isProviderUsable(
        lm: LocationManager,
        allProviders: Set<String>,
        provider: String
    ): Boolean {
        if (provider !in allProviders) return false
        return runCatching { lm.isProviderEnabled(provider) }.getOrDefault(false)
    }

    @SuppressLint("MissingPermission")
    private suspend fun getOneShotCoarseLocation(lm: LocationManager): Location? = withTimeoutOrNull(7000L) {
        val allProviders = runCatching { lm.allProviders.toSet() }.getOrDefault(emptySet())
        if (allProviders.isEmpty()) return@withTimeoutOrNull null

        val lastKnownCandidates = buildList {
            add(LocationManager.NETWORK_PROVIDER)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                add(LocationManager.FUSED_PROVIDER)
            }
            add(LocationManager.PASSIVE_PROVIDER)
            add(LocationManager.GPS_PROVIDER)
        }

        val now = System.currentTimeMillis()
        var bestLastKnown: Location? = null
        for (prov in lastKnownCandidates) {
            if (prov !in allProviders) continue
            val loc = runCatching { lm.getLastKnownLocation(prov) }.getOrNull() ?: continue
            if (!loc.latitude.isFinite() || !loc.longitude.isFinite()) continue
            if (bestLastKnown == null || loc.time > bestLastKnown.time) {
                bestLastKnown = loc
            }
        }

        // Air pressure changes slowly over regional scale; a <60 min cached coarse fix is plenty.
        val freshEnough = bestLastKnown != null && (now - bestLastKnown.time) in 0L..(60L * 60L * 1000L)
        if (freshEnough) return@withTimeoutOrNull bestLastKnown

        // Active providers only (PASSIVE_PROVIDER does not actively request a fix).
        val activeProvider = buildList {
            add(LocationManager.NETWORK_PROVIDER)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                add(LocationManager.FUSED_PROVIDER)
                add(LocationManager.GPS_PROVIDER)
            }
        }.firstOrNull { isProviderUsable(lm, allProviders, it) }
            ?: return@withTimeoutOrNull bestLastKnown

        val freshFix = suspendCancellableCoroutine<Location?> { cont ->
            val resumed = AtomicBoolean(false)
            fun finish(loc: Location?) {
                if (resumed.compareAndSet(false, true) && cont.isActive) {
                    cont.resume(loc)
                }
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                val signal = CancellationSignal()
                cont.invokeOnCancellation { runCatching { signal.cancel() } }
                val started = runCatching {
                    lm.getCurrentLocation(
                        activeProvider,
                        signal,
                        ContextCompat.getMainExecutor(context)
                    ) { loc ->
                        val valid = loc?.takeIf { it.latitude.isFinite() && it.longitude.isFinite() }
                        finish(valid ?: bestLastKnown)
                    }
                    true
                }.getOrDefault(false)
                if (!started) finish(bestLastKnown)
            } else {
                val listener = object : LocationListener {
                    override fun onLocationChanged(location: Location) {
                        runCatching { lm.removeUpdates(this) }
                        val valid = location.takeIf { it.latitude.isFinite() && it.longitude.isFinite() }
                        finish(valid ?: bestLastKnown)
                    }

                    @Deprecated("Deprecated in Java")
                    override fun onStatusChanged(provider: String?, status: Int, extras: android.os.Bundle?) = Unit
                }
                cont.invokeOnCancellation { runCatching { lm.removeUpdates(listener) } }
                val started = runCatching {
                    @Suppress("DEPRECATION")
                    lm.requestSingleUpdate(activeProvider, listener, Looper.getMainLooper())
                    true
                }.getOrDefault(false)
                if (!started) finish(bestLastKnown)
            }
        }

        freshFix ?: bestLastKnown
    }

    companion object {
        internal const val MIN_PRESSURE_HPA = 500f
        internal const val MAX_PRESSURE_HPA = 1100f

        internal fun buildOpenMeteoUrl(latitude: Double, longitude: Double): String {
            val lat = String.format(Locale.US, "%.2f", latitude)
            val lon = String.format(Locale.US, "%.2f", longitude)
            return "https://api.open-meteo.com/v1/forecast?latitude=$lat&longitude=$lon&current=surface_pressure,pressure_msl"
        }

        internal fun parseOpenMeteoPressureJson(body: String): Float? = runCatching {
            if (body.isBlank()) return@runCatching null
            val current = JSONObject(body).optJSONObject("current") ?: return@runCatching null
            val surface = current.optDouble("surface_pressure", Double.NaN)
            val msl = current.optDouble("pressure_msl", Double.NaN)
            val chosen = when {
                surface.isFinite() && surface in MIN_PRESSURE_HPA.toDouble()..MAX_PRESSURE_HPA.toDouble() -> surface
                msl.isFinite() && msl in MIN_PRESSURE_HPA.toDouble()..MAX_PRESSURE_HPA.toDouble() -> msl
                else -> return@runCatching null
            }
            ((chosen * 10.0).roundToInt() / 10f)
        }.getOrNull()
    }
}
