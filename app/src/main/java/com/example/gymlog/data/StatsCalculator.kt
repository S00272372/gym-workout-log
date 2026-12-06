package com.example.gymlog.data

import java.time.DayOfWeek
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.TemporalAdjusters

//all the numbers on the home screen for the current week, monday to sunday
data class WeekStats(
    val workoutsThisWeek: Int,
    val setsThisWeek: Int,
    val volumeThisWeekKg: Double,
    val dayVolumesKg: List<Double>,
    val todayIndex: Int,
    val streakDays: Int
)

//pure kotlin with no android code so every rule can be unit tested on the computer
object StatsCalculator {

    fun compute(
        workouts: List<Workout>,
        sets: List<ExerciseSet>,
        today: LocalDate,
        zone: ZoneId
    ): WeekStats {
        val weekStart = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        val weekEnd = weekStart.plusDays(7)

        fun dateOf(workout: Workout): LocalDate =
            Instant.ofEpochMilli(workout.dateMillis).atZone(zone).toLocalDate()

        val thisWeek = workouts.filter {
            val date = dateOf(it)
            !date.isBefore(weekStart) && date.isBefore(weekEnd)
        }
        val byId = thisWeek.associateBy { it.id }

        //volume is reps times weight, added up for every set of the week
        val dayVolumes = DoubleArray(7)
        var setCount = 0
        for (set in sets) {
            val workout = byId[set.workoutId] ?: continue
            val index = (dateOf(workout).toEpochDay() - weekStart.toEpochDay()).toInt()
            dayVolumes[index] += set.reps * set.weightKg
            setCount++
        }

        return WeekStats(
            workoutsThisWeek = thisWeek.size,
            setsThisWeek = setCount,
            volumeThisWeekKg = dayVolumes.sum(),
            dayVolumesKg = dayVolumes.toList(),
            todayIndex = (today.toEpochDay() - weekStart.toEpochDay()).toInt(),
            streakDays = streak(workouts.map(::dateOf).toSet(), today)
        )
    }

    //days in a row with a workout, it stays alive if the last workout was yesterday
    fun streak(days: Set<LocalDate>, today: LocalDate): Int {
        var day = if (today in days) today else today.minusDays(1)
        var count = 0
        while (day in days) {
            count++
            day = day.minusDays(1)
        }
        return count
    }
}
