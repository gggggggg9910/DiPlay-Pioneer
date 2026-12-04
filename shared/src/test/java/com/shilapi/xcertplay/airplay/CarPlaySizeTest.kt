package com.shilapi.xcertplay.airplay

import org.junit.Assert.assertEquals
import org.junit.Test

class CarPlaySizeTest {
    @Test
    fun `presets map back to themselves`() {
        CarPlaySize.entries.forEach { assertEquals(it, CarPlaySize.fromWidthMillimeters(it.widthMillimeters)) }
    }

    @Test
    fun `older widths snap to the nearest preset`() {
        assertEquals(CarPlaySize.LARGE, CarPlaySize.fromWidthMillimeters(200))
        assertEquals(CarPlaySize.SMALL, CarPlaySize.fromWidthMillimeters(400))
    }

    @Test
    fun `presets fit the reported width range`() {
        CarPlaySize.entries.forEach {
            assertEquals(it.widthMillimeters, AirPlayDisplaySettings.sanitizeWidthPhysicalMm(it.widthMillimeters))
        }
    }

    @Test
    fun `physical length keeps the earlier 25 mm choices on the 5 mm grid`() {
        // #489/#913: the grid is 5 mm and every earlier 25 mm choice is still on it.
        assertEquals(225, AirPlayDisplaySettings.sanitizeWidthPhysicalMm(225))
        assertEquals(230, AirPlayDisplaySettings.sanitizeWidthPhysicalMm(231))
        assertEquals(240, AirPlayDisplaySettings.sanitizeWidthPhysicalMm(240))
        assertEquals(25, AirPlayDisplaySettings.widthPhysicalMmProgress(225))
    }
}
