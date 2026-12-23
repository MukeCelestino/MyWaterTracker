package com.example.mywatertracker

import org.junit.Assert.assertEquals
import org.junit.Test

class VolumeTest {
    @Test fun ozToMlAndBack() {
        assertEquals(710, Volume.ozToMl(24.0))
        assertEquals("24 oz", Volume.formatOz(710))
    }

    @Test fun formatsOneDecimalOnlyWhenNeeded() {
        assertEquals("8", Volume.ozNumber(237))      // one cup
        assertEquals("16.9", Volume.ozNumber(500))   // 500 ml bottle
        assertEquals("0", Volume.ozNumber(0))
    }

    @Test fun oldCupsConvertToEightOunces() {
        assertEquals(237, Volume.cupsToMl(1))
        assertEquals(1893, Volume.cupsToMl(8))
        assertEquals("64 oz", Volume.formatOz(Volume.cupsToMl(8)))
    }

    @Test fun labelShowsQuantityOnlyWhenMoreThanOne() {
        assertEquals("Pink Owala", Volume.label("Pink Owala", 1.0))
        assertEquals("Pink Owala \u00D72", Volume.label("Pink Owala", 2.0))
        assertEquals("Pink Owala \u00D7\u00BD", Volume.label("Pink Owala", 0.5))
    }
}
