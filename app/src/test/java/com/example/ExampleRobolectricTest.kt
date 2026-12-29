package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.engine.AbjadEngine
import com.example.engine.NatalChartEngine
import com.example.model.AppSettings
import com.example.model.CityLocation
import com.example.model.NameEnergyType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @Test
    fun `read app name from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("ماورای من", appName)
    }

    @Test
    fun `strict zero calculation for G Ch P Zh`() {
        val settings = AppSettings()
        // گ = 0, چ = 0, پ = 0, ژ = 0
        val pResult = AbjadEngine.calculateAbjad("پژچگ", settings = settings)
        assertEquals(0, pResult.kabirSum)
        assertEquals(0, pResult.saghirSum)
        pResult.breakdowns.forEach {
            assertTrue(it.isZeroSpecialLetter)
            assertEquals(0, it.valueKabir)
            assertEquals(0, it.valueSaghir)
        }
    }

    @Test
    fun `abjad calculation for standard name with zero letters`() {
        val settings = AppSettings()
        // کوروش: ک (20) + و (6) + ر (200) + و (6) + ش (300) = 532
        val res = AbjadEngine.calculateAbjad("کوروش", settings = settings)
        assertEquals(532, res.kabirSum)
        
        // بابک: ب (2) + ا (1) + ب (2) + ک (20) = 25
        val resBabak = AbjadEngine.calculateAbjad("بابک", settings = settings)
        assertEquals(25, resBabak.kabirSum)
    }

    @Test
    fun `nahs and sad classification logic`() {
        // Checking Ali is flagged as NAHS
        val nahsCheck = AbjadEngine.evaluateNameStatus("علی")
        assertEquals(NameEnergyType.NAHS, nahsCheck)

        // Checking Cyrus / آرش is flagged as SAD
        val sadCheck = AbjadEngine.evaluateNameStatus("آرش")
        assertEquals(NameEnergyType.SAD, sadCheck)

        // Random name outside lists is UNKNOWN
        val unknownCheck = AbjadEngine.evaluateNameStatus("یک‌نام‌فرضی‌نامشخص")
        assertEquals(NameEnergyType.UNKNOWN, unknownCheck)
    }

    @Test
    fun `zodiac calculation modulo 12`() {
        // 13 % 12 = 1 -> Aries
        val profile = AbjadEngine.computeCosmicProfile(13)
        assertEquals(1, profile.zodiacNumber)
        assertEquals("Fire", profile.elementEn)

        // 12 % 12 = 0 -> Pisces (12)
        val profilePisces = AbjadEngine.computeCosmicProfile(12)
        assertEquals(12, profilePisces.zodiacNumber)
        assertEquals("Water", profilePisces.elementEn)
    }

    @Test
    fun `natal chart calculation verifies ascendant and sun position`() {
        val tehran = CityLocation("تهران", "Tehran", 35.6892, 51.3890, 3.5)
        val natal = NatalChartEngine.calculateNatalChart(
            year = 2000,
            month = 6,
            day = 21,
            hour = 12,
            minute = 0,
            city = tehran
        )
        assertNotNull(natal.ascendant)
        assertNotNull(natal.sunSign)
        assertNotNull(natal.moonSign)
        assertEquals(11, natal.planets.size)
    }
}
