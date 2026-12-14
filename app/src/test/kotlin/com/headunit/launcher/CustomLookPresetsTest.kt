package com.headunit.launcher

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CustomLookPresetsTest {
    private val validBases = setOf("mapbox", "horizon", "twilight", "mono", "ember", "arctic")
    private val partKeys = CustomLook.parts.map { it.key }.toSet()

    @Test fun presetIdsAreUniqueAndNonBlank() {
        val ids = CustomLook.presets.map { it.id }
        assertTrue("preset ids must not be blank", ids.all { it.isNotBlank() })
        assertEquals("preset ids must be unique", ids.toSet().size, ids.size)
    }

    @Test fun everyPresetHasValidHexColours() {
        for (p in CustomLook.presets) {
            for ((key, hex) in p.day.colours + p.night.colours) {
                assertTrue("$key in ${p.id} day/night must be valid hex: $hex", CustomLook.validHex(hex))
            }
            assertTrue("${p.id} day route must be valid hex", CustomLook.validHex(p.day.route))
            assertTrue("${p.id} night route must be valid hex", CustomLook.validHex(p.night.route))
        }
    }

    @Test fun presetLookupFindsEachPresetAndReturnsNullForUnknown() {
        for (p in CustomLook.presets) {
            assertEquals(p.id, CustomLook.preset(p.id)?.id)
        }
        assertNull(CustomLook.preset("nope"))
        assertNull(CustomLook.preset(""))
    }

    @Test fun dayAndNightSpecsDiffer() {
        for (p in CustomLook.presets) {
            assertNotEquals("${p.id} day and night should differ", p.day, p.night)
        }
    }

    @Test fun everyPresetUsesKnownPartsAndBasesAndValidWidth() {
        for (p in CustomLook.presets) {
            assertTrue("${p.id} base must be a known base", p.base in validBases)
            assertTrue("${p.id} width must be 60..180", p.width in 60..180)
            for (key in p.day.colours.keys + p.night.colours.keys) {
                assertTrue("${p.id} uses unknown part key $key", key in partKeys)
            }
        }
    }
}
