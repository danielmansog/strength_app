package com.strength.app.ui.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class FormattersTest {

    @Test
    fun weight_dropsTrailingZeros_andUsesSpanishDecimalComma() {
        assertEquals("80", Fmt.weight(80.0))
        assertEquals("82,5", Fmt.weight(82.5))
        assertEquals("1,25", Fmt.weight(1.25))
    }

    @Test
    fun weightInput_isEmptyForZero_andHasNoGroupingSeparator() {
        assertEquals("", Fmt.weightInput(0.0))
        assertEquals("100", Fmt.weightInput(100.0))
        assertEquals("1250", Fmt.weightInput(1250.0))
        assertEquals("82,5", Fmt.weightInput(82.5))
    }

    @Test
    fun parseDecimal_acceptsCommaAndDot() {
        assertEquals(82.5, Fmt.parseDecimal("82,5")!!, 0.0001)
        assertEquals(82.5, Fmt.parseDecimal("82.5")!!, 0.0001)
        assertEquals(80.0, Fmt.parseDecimal("80,")!!, 0.0001)
        assertNull(Fmt.parseDecimal(""))
        assertNull(Fmt.parseDecimal("abc"))
    }

    @Test
    fun weightInput_roundTripsThroughParse() {
        listOf(2.5, 20.0, 62.5, 101.25, 180.0).forEach { kg ->
            assertEquals(kg, Fmt.parseDecimal(Fmt.weightInput(kg))!!, 0.0001)
        }
    }

    @Test
    fun clock_formatsMinutesAndHours() {
        assertEquals("00:00", Fmt.clock(0))
        assertEquals("01:05", Fmt.clock(65))
        assertEquals("1:00:05", Fmt.clock(3605))
        assertEquals("00:00", Fmt.clock(-10))
    }

    @Test
    fun duration_andRest_areHumanReadable() {
        assertEquals("45 min", Fmt.duration(45 * 60))
        assertEquals("1 h 05 min", Fmt.duration(65 * 60))
        assertEquals("45 s", Fmt.rest(45))
        assertEquals("2 min", Fmt.rest(120))
        assertEquals("2:30 min", Fmt.rest(150))
    }

    @Test
    fun repRange_andPlural() {
        assertEquals("8", Fmt.repRange(8, 8))
        assertEquals("8–12", Fmt.repRange(8, 12))
        assertEquals("1 serie", Fmt.plural(1, "serie", "series"))
        assertEquals("3 series", Fmt.plural(3, "serie", "series"))
    }

    @Test
    fun volumeCompact_switchesToTonnesFromTenThousand() {
        assertEquals("850 kg", Fmt.volumeCompact(850.0))
        assertEquals("12,4 t", Fmt.volumeCompact(12_400.0))
    }
}
