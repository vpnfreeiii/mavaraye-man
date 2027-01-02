package com.example

import com.example.engine.AbjadEngine
import com.example.engine.BirthElement
import com.example.engine.BirthTemperament
import com.example.engine.SunTimes
import com.example.engine.JalaliCalendar
import com.example.engine.ThreeNameAbjad
import com.example.engine.TiamnesisCalendar
import com.example.engine.TraditionalZodiac
import com.example.engine.WafqSquare
import com.example.model.NameEnergyType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import java.util.Calendar
import java.util.TimeZone
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun `name status is the same for person mother and father`() {
        // Finglish and spelling variants must give one result everywhere
        val cases = mapOf(
            "علی" to NameEnergyType.NAHS,
            "ali" to NameEnergyType.NAHS,
            "روح الله" to NameEnergyType.NAHS,
            "روح‌الله" to NameEnergyType.NAHS,
            "آرش" to NameEnergyType.SAD,
            "ارش" to NameEnergyType.SAD,
            "arash" to NameEnergyType.SAD,
            "Diana" to NameEnergyType.SAD,
            "یک‌نام‌فرضی‌نامشخص" to NameEnergyType.UNKNOWN
        )
        for ((name, expected) in cases) {
            assertEquals(name, expected, AbjadEngine.evaluateNameStatus(name))
            assertEquals(name, expected, ThreeNameAbjad.statusOf(name))
        }
        assertEquals(NameEnergyType.UNKNOWN, ThreeNameAbjad.statusOf(null))
    }

    @Test
    fun `cosmic profile and traditional zodiac agree`() {
        for (sum in 1..24) {
            val cosmic = AbjadEngine.computeCosmicProfile(sum)
            val traditional = TraditionalZodiac.fromAbjadSum(sum)
            assertEquals(traditional.signNumber, cosmic.zodiacNumber)
            assertEquals(traditional.elementEn, cosmic.elementEn)
            assertEquals(traditional.metalFa, cosmic.cosmicMetalFa)
            assertEquals(traditional.metalEn, cosmic.cosmicMetalEn)
            assertEquals(traditional.dayFa, cosmic.planetaryDayFa)
        }
        // Virgo metal is Mercury's metal in the single canonical table
        assertEquals("جیوه", AbjadEngine.computeCosmicProfile(6).cosmicMetalFa)
    }

    @Test
    fun `jalali conversion is shared and leap years are checked`() {
        assertEquals(Triple(1403, 1, 1), JalaliCalendar.toJalali(2024, 3, 20))
        assertEquals(Triple(1404, 1, 1), JalaliCalendar.toJalali(2025, 3, 21))
        assertEquals(Triple(2025, 3, 20), JalaliCalendar.toGregorian(1403, 12, 30))

        // Tiamnesis uses the same converter
        assertEquals(
            JalaliCalendar.toJalali(2000, 6, 21),
            TiamnesisCalendar.gregorianToJalali(2000, 6, 21)
        )
        assertEquals(
            JalaliCalendar.toGregorian(1379, 4, 1),
            TiamnesisCalendar.jalaliToGregorian(1379, 4, 1)
        )

        // 30 Esfand exists only in leap years: 1403 is leap, 1404 is not
        assertTrue(JalaliCalendar.isValidJalali(1403, 12, 30))
        assertFalse(JalaliCalendar.isValidJalali(1404, 12, 30))
        assertFalse(JalaliCalendar.isValidJalali(1403, 7, 31))
    }

    @Test
    fun `birth temperament cycles water earth fire air from first jalali month`() {
        // Farvardin..Esfand: آب، خاک، آتش، باد repeating
        val expected = listOf(
            BirthElement.WATER, // Farvardin
            BirthElement.EARTH, // Ordibehesht
            BirthElement.FIRE, // Khordad
            BirthElement.AIR, // Tir
            BirthElement.WATER, // Mordad
            BirthElement.EARTH, // Shahrivar
            BirthElement.FIRE, // Mehr
            BirthElement.AIR, // Aban
            BirthElement.WATER, // Azar
            BirthElement.EARTH, // Dey
            BirthElement.FIRE, // Bahman
            BirthElement.AIR // Esfand
        )
        for ((index, element) in expected.withIndex()) {
            assertEquals(
                JalaliCalendar.MONTHS_EN[index],
                element,
                BirthTemperament.temperamentForJalaliMonth(index + 1)
            )
        }
    }

    @Test
    fun `birth temperament cycles water earth fire air from january`() {
        // January..December: Water, Earth, Fire, Air repeating
        val expected = listOf(
            BirthElement.WATER, // January
            BirthElement.EARTH, // February
            BirthElement.FIRE, // March
            BirthElement.AIR, // April
            BirthElement.WATER, // May
            BirthElement.EARTH, // June
            BirthElement.FIRE, // July
            BirthElement.AIR, // August
            BirthElement.WATER, // September
            BirthElement.EARTH, // October
            BirthElement.FIRE, // November
            BirthElement.AIR // December
        )
        for ((index, element) in expected.withIndex()) {
            assertEquals(
                "Gregorian month ${index + 1}",
                element,
                BirthTemperament.temperamentForGregorianMonth(index + 1)
            )
        }
    }

    @Test
    fun `birth temperament rejects months outside 1 to 12`() {
        for (month in listOf(-1, 0, 13, 100)) {
            assertNull(BirthTemperament.temperamentForJalaliMonth(month))
            assertNull(BirthTemperament.temperamentForGregorianMonth(month))
        }
    }

    @Test
    fun `birth element names in persian and english`() {
        assertEquals("آبی", BirthElement.WATER.temperamentFa)
        assertEquals("خاکی", BirthElement.EARTH.temperamentFa)
        assertEquals("آتشی", BirthElement.FIRE.temperamentFa)
        assertEquals("بادی", BirthElement.AIR.temperamentFa)
        assertEquals("Water", BirthElement.WATER.temperamentEn)
        assertEquals("Earth", BirthElement.EARTH.temperamentEn)
        assertEquals("Fire", BirthElement.FIRE.temperamentEn)
        assertEquals("Air", BirthElement.AIR.temperamentEn)
    }

    @Test
    fun `sunrise sunset for Bandar Deylam in winter`() {
        val cal = Calendar.getInstance(TimeZone.getTimeZone("Asia/Tehran")).apply {
            set(2026, Calendar.DECEMBER, 30, 12, 0, 0)
        }
        val sun = SunTimes.forDate(cal, 30.05, 50.27, 3.5)
        // Known values within a few minutes: 07:04 / 17:18
        assertEquals(7 * 60 + 4.0, sun.sunriseMinutes, 4.0)
        assertEquals(17 * 60 + 18.0, sun.sunsetMinutes, 4.0)
    }

    @Test
    fun `planetary hours are temporal and one is current`() {
        val cal = Calendar.getInstance(TimeZone.getTimeZone("Asia/Tehran")).apply {
            set(2026, Calendar.DECEMBER, 30, 12, 0, 0)
        }
        val hours = AbjadEngine.calculatePlanetaryHours(cal)
        assertEquals(24, hours.size)
        assertEquals(1, hours.count { it.isCurrent })
        // Winter day hour in Deylam is shorter than 60 minutes:
        // first day hour starts at sunrise about 07:04.
        assertEquals("07:04", hours.first().startTime)
        // Night starts at sunset about 17:18.
        assertEquals("17:18", hours[12].startTime)
    }

    @Test
    fun `before sunrise previous day still rules`() {
        // 2026-12-30 is Wednesday; 03:00 is still Tuesday night,
        // so the first day hour belongs to Mars (Tuesday ruler).
        val cal = Calendar.getInstance(TimeZone.getTimeZone("Asia/Tehran")).apply {
            set(2026, Calendar.DECEMBER, 30, 3, 0, 0)
        }
        val hours = AbjadEngine.calculatePlanetaryHours(cal)
        assertEquals("Mars", hours.first().planetNameEn)
        assertEquals(1, hours.count { it.isCurrent })
        assertEquals(false, hours.first { it.isCurrent }.isDay)
    }

    @Test
    fun `triangle wafq without correction sums exactly`() {
        val wafq = WafqSquare.build(total = 90, side = 3)!!
        assertEquals(26, wafq.key)
        assertEquals(34, wafq.lock)
        assertEquals(0, wafq.remainder)
        assertNull(wafq.correctionHouse)
        assertEquals(
            listOf(
                listOf(29, 34, 27),
                listOf(28, 30, 32),
                listOf(33, 26, 31)
            ),
            wafq.cells
        )
        assertEquals(listOf(90, 90, 90), wafq.rowSums)
        assertEquals(listOf(90, 90, 90), wafq.columnSums)
        assertEquals(90, wafq.mainDiagonalSum)
        assertEquals(90, wafq.antiDiagonalSum)
    }

    @Test
    fun `triangle wafq correction follows traditional houses`() {
        val remainderOne = WafqSquare.build(total = 91, side = 3)!!
        assertEquals(26, remainderOne.key)
        assertEquals(1, remainderOne.remainder)
        assertEquals(7, remainderOne.correctionHouse)
        assertEquals(listOf(91, 91, 91), remainderOne.rowSums)
        assertEquals(listOf(91, 91, 91), remainderOne.columnSums)
        assertEquals(91, remainderOne.antiDiagonalSum)
        assertEquals(90, remainderOne.mainDiagonalSum)

        val remainderTwo = WafqSquare.build(total = 92, side = 3)!!
        assertEquals(26, remainderTwo.key)
        assertEquals(2, remainderTwo.remainder)
        assertEquals(4, remainderTwo.correctionHouse)
        assertEquals(listOf(92, 92, 92), remainderTwo.rowSums)
        assertEquals(listOf(92, 92, 92), remainderTwo.columnSums)
        assertEquals(92, remainderTwo.antiDiagonalSum)
        assertEquals(93, remainderTwo.mainDiagonalSum)
    }

    @Test
    fun `square wafq sums exactly with every correction`() {
        for (total in listOf(34, 35, 36, 37, 110, 111, 112, 113)) {
            val wafq = WafqSquare.build(total = total, side = 4)!!
            assertEquals(total, wafq.rowSums.toSet().single())
            assertEquals(total, wafq.columnSums.toSet().single())
            assertEquals(total, wafq.mainDiagonalSum)
            assertEquals(total, wafq.antiDiagonalSum)
            assertEquals(16, wafq.cells.flatten().toSet().size)
        }

        assertEquals(13, WafqSquare.build(total = 35, side = 4)!!.correctionHouse)
        assertEquals(9, WafqSquare.build(total = 36, side = 4)!!.correctionHouse)
        assertEquals(5, WafqSquare.build(total = 37, side = 4)!!.correctionHouse)
        assertNull(WafqSquare.build(total = 110, side = 4)!!.correctionHouse)
    }

    @Test
    fun `wafq rejects numbers below the traditional minimum`() {
        assertNull(WafqSquare.build(total = 14, side = 3))
        assertNull(WafqSquare.build(total = 33, side = 4))
        assertNull(WafqSquare.build(total = 90, side = 5))
    }
}
