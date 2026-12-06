package com.example.gymlog

import com.example.gymlog.data.ExerciseSet
import com.example.gymlog.data.StatsCalculator
import com.example.gymlog.data.Workout
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId

//local unit test of the week numbers, 7 december 2026 is a monday
class StatsCalculatorTest {

    private val zone = ZoneId.of("UTC")
    private val wednesday = LocalDate.of(2026, 12, 9)

    private fun workout(id: Long, date: LocalDate) = Workout(
        id = id,
        name = "Workout $id",
        //noon so the day is the same in every time zone
        dateMillis = date.atTime(12, 0).atZone(zone).toInstant().toEpochMilli()
    )

    private fun set(workoutId: Long, reps: Int, kg: Double) =
        ExerciseSet(workoutId = workoutId, exerciseName = "Bench press", reps = reps, weightKg = kg)

    @Test
    fun streak_countsDaysInARowEndingToday() {
        val days = setOf(wednesday, wednesday.minusDays(1), wednesday.minusDays(2))

        assertEquals(3, StatsCalculator.streak(days, wednesday))
    }

    @Test
    fun streak_staysAliveWhenTheLastWorkoutWasYesterday() {
        val days = setOf(wednesday.minusDays(1), wednesday.minusDays(2))

        assertEquals(2, StatsCalculator.streak(days, wednesday))
    }

    @Test
    fun streak_isZeroAfterAMissedDay() {
        val days = setOf(wednesday.minusDays(2), wednesday.minusDays(3))

        assertEquals(0, StatsCalculator.streak(days, wednesday))
    }

    @Test
    fun streak_isZeroWithoutWorkouts() {
        assertEquals(0, StatsCalculator.streak(emptySet(), wednesday))
    }

    @Test
    fun weekCount_ignoresWorkoutsFromLastWeek() {
        val workouts = listOf(
            workout(1, LocalDate.of(2026, 12, 6)),
            workout(2, LocalDate.of(2026, 12, 7)),
            workout(3, wednesday)
        )

        val stats = StatsCalculator.compute(workouts, emptyList(), wednesday, zone)

        assertEquals(2, stats.workoutsThisWeek)
    }

    @Test
    fun volume_isRepsTimesWeightAddedUpPerDay() {
        val workouts = listOf(workout(1, LocalDate.of(2026, 12, 7)), workout(2, wednesday))
        val sets = listOf(set(1, 10, 50.0), set(1, 8, 60.0), set(2, 5, 100.0))

        val stats = StatsCalculator.compute(workouts, sets, wednesday, zone)

        assertEquals(3, stats.setsThisWeek)
        assertEquals(1480.0, stats.volumeThisWeekKg, 0.0)
        assertEquals(980.0, stats.dayVolumesKg[0], 0.0)
        assertEquals(0.0, stats.dayVolumesKg[1], 0.0)
        assertEquals(500.0, stats.dayVolumesKg[2], 0.0)
    }

    @Test
    fun setsOfOldWorkouts_areNotCounted() {
        val workouts = listOf(workout(1, LocalDate.of(2026, 11, 20)))

        val stats = StatsCalculator.compute(workouts, listOf(set(1, 10, 50.0)), wednesday, zone)

        assertEquals(0, stats.setsThisWeek)
        assertEquals(0.0, stats.volumeThisWeekKg, 0.0)
    }

    @Test
    fun weekStartsOnMonday_soSundayIsTheLastDay() {
        val sunday = LocalDate.of(2026, 12, 6)

        val stats = StatsCalculator.compute(emptyList(), emptyList(), sunday, zone)

        assertEquals(6, stats.todayIndex)
    }
}
