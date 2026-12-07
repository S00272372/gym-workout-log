package com.example.gymlog

import com.example.gymlog.data.ExerciseSet
import com.example.gymlog.data.Workout
import com.example.gymlog.data.WorkoutRepository
import com.example.gymlog.data.WorkoutWithSets
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

//local unit test of the repeat workout copy, the fake dao keeps everything in lists
class WorkoutRepositoryTest {

    private val dao = FakeWorkoutDao()
    private val repository = WorkoutRepository(dao)

    //a saved workout with two sets and a photo, the same shape the detail screen gives the viewmodel
    private suspend fun savedWorkout(): WorkoutWithSets {
        val id = dao.insertWorkout(
            Workout(name = "Push day", dateMillis = 1000L, notes = "felt strong", photoUri = "file:///old.jpg")
        )
        dao.insertSet(ExerciseSet(workoutId = id, exerciseName = "Bench press", reps = 8, weightKg = 60.0))
        dao.insertSet(ExerciseSet(workoutId = id, exerciseName = "Squat", reps = 5, weightKg = 80.0))
        return WorkoutWithSets(dao.workouts[0], dao.sets.toList())
    }

    @Test
    fun repeatWorkout_copiesTheWorkoutAndItsSetsForToday() = runBlocking {
        val source = savedWorkout()

        val newId = repository.repeatWorkout(source, nowMillis = 5000L)

        assertEquals(2, dao.workouts.size)
        val copy = dao.workouts.first { it.id == newId }
        assertEquals("Push day", copy.name)
        assertEquals("felt strong", copy.notes)
        assertEquals(5000L, copy.dateMillis)
        assertNull(copy.photoUri)
        assertEquals(2, dao.sets.count { it.workoutId == newId })
    }

    @Test
    fun repeatWorkout_leavesTheOldWorkoutAsItWas() = runBlocking {
        val source = savedWorkout()

        repository.repeatWorkout(source, nowMillis = 5000L)

        val old = dao.workouts.first { it.id == source.workout.id }
        assertEquals(1000L, old.dateMillis)
        assertEquals("file:///old.jpg", old.photoUri)
        assertEquals(2, dao.sets.count { it.workoutId == old.id })
    }
}
