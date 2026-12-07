package com.example.gymlog

import com.example.gymlog.data.ExerciseSet
import com.example.gymlog.data.personalRecords
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

//local unit test of the personal record rules, plain kotlin so no phone is needed
class RecordCalculatorTest {

    private fun set(workoutId: Long, name: String, kg: Double) =
        ExerciseSet(workoutId = workoutId, exerciseName = name, reps = 5, weightKg = kg)

    @Test
    fun heavierThanEveryEarlierWorkout_isANewRecord() {
        val now = listOf(set(2, "Bench press", 65.0))
        val all = now + set(1, "Bench press", 60.0)

        val result = personalRecords(2, now, all)

        assertEquals(1, result.size)
        assertEquals(65.0, result[0].bestKg, 0.0)
        assertTrue(result[0].isNewRecord)
    }

    @Test
    fun lighterThanAnEarlierWorkout_showsTheOldBestWithoutTheBadge() {
        val now = listOf(set(2, "Bench press", 55.0))
        val all = now + set(1, "Bench press", 60.0)

        val result = personalRecords(2, now, all)

        assertEquals(60.0, result[0].bestKg, 0.0)
        assertFalse(result[0].isNewRecord)
    }

    @Test
    fun firstTimeDoingAnExercise_hasNoBadge() {
        val now = listOf(set(1, "Squat", 80.0))

        val result = personalRecords(1, now, now)

        assertEquals(80.0, result[0].bestKg, 0.0)
        assertFalse(result[0].isNewRecord)
    }

    @Test
    fun severalSetsOfOneExercise_useTheHeaviest() {
        val now = listOf(set(2, "Squat", 80.0), set(2, "squat", 90.0))
        val all = now + set(1, "Squat", 85.0)

        val result = personalRecords(2, now, all)

        assertEquals(1, result.size)
        assertEquals(90.0, result[0].bestKg, 0.0)
        assertTrue(result[0].isNewRecord)
    }

    @Test
    fun exerciseWithoutWeight_isLeftOut() {
        val now = listOf(set(1, "Push ups", 0.0))

        assertTrue(personalRecords(1, now, now).isEmpty())
    }
}
