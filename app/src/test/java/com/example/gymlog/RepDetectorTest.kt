package com.example.gymlog

import com.example.gymlog.sensors.RepDetector
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

//local unit test the detector has no android code so it runs on the computer
class RepDetectorTest {

    @Test
    fun phoneAtRest_countsNoReps() {
        val detector = RepDetector()
        var reps = 0
        //9.8 is gravity on a phone that is not moving
        for (i in 0 until 20) {
            if (detector.onSample(9.8f, i * 100L)) reps++
        }
        assertEquals(0, reps)
    }

    @Test
    fun onePeak_countsOneRep() {
        val detector = RepDetector()
        assertFalse(detector.onSample(9.8f, 0L))
        assertTrue(detector.onSample(15f, 100L))
        assertFalse(detector.onSample(9.8f, 200L))
    }

    @Test
    fun peakThatNeverCalmsDown_countsOnlyOnce() {
        val detector = RepDetector(minGapMillis = 0L)
        assertTrue(detector.onSample(15f, 0L))
        //still above the lower limit so the detector is not ready for a new rep
        assertFalse(detector.onSample(15f, 1000L))
        assertFalse(detector.onSample(11f, 2000L))
        assertFalse(detector.onSample(15f, 3000L))
    }

    @Test
    fun twoPeaksWithCalmBetween_countTwoReps() {
        val detector = RepDetector()
        assertTrue(detector.onSample(15f, 0L))
        assertFalse(detector.onSample(9.8f, 200L))
        assertTrue(detector.onSample(15f, 700L))
    }

    @Test
    fun peakTooSoonAfterPreviousRep_isIgnored() {
        val detector = RepDetector()
        assertTrue(detector.onSample(15f, 0L))
        assertFalse(detector.onSample(9.8f, 100L))
        //only 200 ms after the last rep and the minimum gap is 500 ms
        assertFalse(detector.onSample(15f, 200L))
    }
}
