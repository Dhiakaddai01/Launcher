package com.vela.launcher.domain.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class UnitConverterTest {

    @Test
    fun convertsLengthMassTemperatureAndDataUnits() {
        val kmToMi = UnitConverter.convertIfMatch("10 km to mi")
        assertNotNull(kmToMi)
        assertEquals("6.2137", kmToMi!!.outputValueFormatted)
        assertEquals("mi", kmToMi.targetUnitLabel)

        val cToF = UnitConverter.convertIfMatch("25 c in f")
        assertNotNull(cToF)
        assertEquals("77", cToF!!.outputValueFormatted)
        assertEquals("f", cToF.targetUnitLabel)

        val gbToMb = UnitConverter.convertIfMatch("2 gb to mb")
        assertNotNull(gbToMb)
        assertEquals("2048", gbToMb!!.outputValueFormatted)
        assertEquals("MB", gbToMb.targetUnitLabel)

        val kgToLb = UnitConverter.convertIfMatch("1 kg to lb")
        assertNotNull(kgToLb)
        assertEquals("2.2046", kgToLb!!.outputValueFormatted)
    }

    @Test
    fun rejectsIncompatibleOrMalformedUnitQueries() {
        assertNull(UnitConverter.convertIfMatch("10 km to kg"))
        assertNull(UnitConverter.convertIfMatch("10 km to km"))
        assertNull(UnitConverter.convertIfMatch("hello world"))
    }
}
