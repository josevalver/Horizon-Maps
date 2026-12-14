package com.headunit.launcher

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CarAreaTest {
    @Test fun fullScreenPassesUnchanged() {
        val r = CarArea.Rect(0, 0, 1280, 720)
        assertEquals(r, CarArea.fit(r, null, null, 1280, 720))
    }

    @Test fun rightOverflowIsClampedNotRejected() {
        val r = CarArea.Rect(0, 0, 1920, 720)
        assertEquals(CarArea.Rect(0, 0, 1280, 720), CarArea.fit(r, null, null, 1280, 720))
    }

    @Test fun genuineStripAccepted() {
        val r = CarArea.Rect(0, 520, 1280, 720)
        assertEquals(r, CarArea.fit(r, null, null, 1280, 720))
    }

    @Test fun sliverRejectedInFavourOfPrevious() {
        val reported = CarArea.Rect(0, 0, 1280, 40)
        val previous = CarArea.Rect(0, 100, 1280, 620)
        assertEquals(previous, CarArea.fit(reported, previous, null, 1280, 720))
    }

    @Test fun nullReportedWithValidStableFallsBackToStable() {
        val stable = CarArea.Rect(0, 0, 1280, 720)
        assertEquals(stable, CarArea.fit(null, null, stable, 1280, 720))
    }

    @Test fun allNullReturnsNull() {
        assertNull(CarArea.fit(null, null, null, 1280, 720))
    }

    @Test fun rectOutsideSurfaceClampsToEmptyAndRejects() {
        val reported = CarArea.Rect(2000, 2000, 3000, 3000)
        val previous = CarArea.Rect(0, 100, 1280, 620)
        assertEquals(previous, CarArea.fit(reported, previous, null, 1280, 720))
    }

    @Test fun heightBoundary() {
        val wide = 1280
        assertNull(CarArea.fit(CarArea.Rect(0, 0, 1280, 63), null, null, wide, 720))
        assertEquals(CarArea.Rect(0, 0, 1280, 64), CarArea.fit(CarArea.Rect(0, 0, 1280, 64), null, null, wide, 720))
    }

    @Test fun widthFloorOnWideSurface() {
        assertNull(CarArea.fit(CarArea.Rect(0, 0, 239, 200), null, null, 2000, 720))
        assertEquals(CarArea.Rect(0, 0, 240, 200), CarArea.fit(CarArea.Rect(0, 0, 240, 200), null, null, 2000, 720))
    }

    @Test fun widthFloorTwentyPercentOnNarrowSurface() {
        assertNull(CarArea.fit(CarArea.Rect(0, 0, 79, 200), null, null, 400, 720))
        assertEquals(CarArea.Rect(0, 0, 80, 200), CarArea.fit(CarArea.Rect(0, 0, 80, 200), null, null, 400, 720))
    }
}
