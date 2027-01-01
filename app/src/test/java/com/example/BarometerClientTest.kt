package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.hardware.BarometerClient
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.Locale

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class BarometerClientTest {

    @Test
    fun buildOpenMeteoUrl_usesDotDecimalRegardlessOfLocale() {
        val original = Locale.getDefault()
        try {
            Locale.setDefault(Locale.GERMANY)
            val url = BarometerClient.buildOpenMeteoUrl(51.5074, -0.1278)
            assertEquals(
                "https://api.open-meteo.com/v1/forecast?latitude=51.51&longitude=-0.13&current=surface_pressure,pressure_msl",
                url
            )
        } finally {
            Locale.setDefault(original)
        }
    }

    @Test
    fun parseOpenMeteoPressureJson_handlesValidFallbackAndInvalidPayloads() {
        val normal = """{"current":{"surface_pressure":1013.24,"pressure_msl":1015.0}}"""
        assertEquals(1013.2f, BarometerClient.parseOpenMeteoPressureJson(normal))

        val highAltitude = """{"current":{"surface_pressure":774.6}}"""
        assertEquals(774.6f, BarometerClient.parseOpenMeteoPressureJson(highAltitude))

        val fallbackToMsl = """{"current":{"surface_pressure":null,"pressure_msl":1009.86}}"""
        assertEquals(1009.9f, BarometerClient.parseOpenMeteoPressureJson(fallbackToMsl))

        assertNull(BarometerClient.parseOpenMeteoPressureJson(""))
        assertNull(BarometerClient.parseOpenMeteoPressureJson("""{"error":true}"""))
        assertNull(BarometerClient.parseOpenMeteoPressureJson("""{"current":{"surface_pressure":12.0}}"""))
        assertNull(BarometerClient.parseOpenMeteoPressureJson("not json"))
    }

    @Test
    fun fetchOneShotOpenMeteoPressure_returnsFailureInsteadOfCrashingWithoutPermission() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val client = BarometerClient(context)
        val result = client.fetchOneShotOpenMeteoPressure()
        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull() is SecurityException)
    }
}
