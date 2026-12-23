package com.example.mywatertracker

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class QuantityTest {
    @Test fun parsesWholeDecimalAndFractions() {
        assertEquals(2.0, Quantity.parse("2")!!, 1e-9)
        assertEquals(0.5, Quantity.parse("0.5")!!, 1e-9)
        assertEquals(0.5, Quantity.parse("1/2")!!, 1e-9)
        assertEquals(1.0 / 3, Quantity.parse("1/3")!!, 1e-9)
        assertEquals(0.75, Quantity.parse(" 3/4 ")!!, 1e-9)
        assertEquals(1.5, Quantity.parse("1 1/2")!!, 1e-9)
    }

    @Test fun rejectsBadInput() {
        assertNull(Quantity.parse(""))
        assertNull(Quantity.parse("abc"))
        assertNull(Quantity.parse("0"))
        assertNull(Quantity.parse("1/0"))
        assertNull(Quantity.parse("1/2/3"))
        assertNull(Quantity.parse("-1"))
        assertNull(Quantity.parse("1 2"))
        assertNull(Quantity.parse("1000"))
    }

    @Test fun formatsCommonFractionsNicely() {
        assertEquals("\u00BD", Quantity.format(0.5))
        assertEquals("\u2153", Quantity.format(1.0 / 3))
        assertEquals("\u2154", Quantity.format(2.0 / 3))
        assertEquals("\u00BE", Quantity.format(0.75))
        assertEquals("1\u00BD", Quantity.format(1.5))
        assertEquals("2", Quantity.format(2.0))
        assertEquals("0.4", Quantity.format(0.4))
    }

    @Test fun halfOfA24ozBottleIs12oz() {
        val ml = (Volume.ozToMl(24.0) * Quantity.parse("1/2")!!).let { Math.round(it).toInt() }
        assertEquals("12 oz", Volume.formatOz(ml))
    }
}
