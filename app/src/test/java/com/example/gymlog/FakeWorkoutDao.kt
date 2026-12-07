package com.example.gymlog

import com.example.gymlog.data.ExerciseSet
import com.example.gymlog.data.Workout
import com.example.gymlog.data.WorkoutDao
import com.example.gymlog.data.WorkoutWithSets
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

//a fake dao that keeps everything in lists so the viewmodel tests need no database
class FakeWorkoutDao : WorkoutDao {

    val workouts = mutableListOf<Workout>()
    val sets = mutableListOf<ExerciseSet>()
    private var nextId = 1L

    override suspend fun insertWorkout(workout: Workout): Long {
        val id = nextId++
        workouts.add(workout.copy(id = id))
        return id
    }

    override suspend fun insertSet(set: ExerciseSet): Long {
        val id = nextId++
        sets.add(set.copy(id = id))
        return id
    }

    override fun observeWorkouts(): Flow<List<Workout>> = flowOf(workouts.toList())

    override fun observeAllSets(): Flow<List<ExerciseSet>> = flowOf(sets.toList())

    override fun observeExerciseNames(): Flow<List<String>> =
        flowOf(sets.map { it.exerciseName }.distinct().sorted())

    override fun observeWorkoutWithSets(workoutId: Long): Flow<WorkoutWithSets?> = flowOf(null)

    override suspend fun getWorkout(workoutId: Long): Workout? =
        workouts.find { it.id == workoutId }

    override suspend fun countWorkoutsSince(sinceMillis: Long): Int =
        workouts.count { it.dateMillis >= sinceMillis }

    override suspend fun updateWorkout(workout: Workout) {
        val index = workouts.indexOfFirst { it.id == workout.id }
        if (index >= 0) workouts[index] = workout
    }

    override suspend fun updateSet(set: ExerciseSet) {
        val index = sets.indexOfFirst { it.id == set.id }
        if (index >= 0) sets[index] = set
    }

    override suspend fun deleteWorkout(workout: Workout) {
        workouts.removeAll { it.id == workout.id }
        sets.removeAll { it.workoutId == workout.id }
    }

    override suspend fun deleteSet(set: ExerciseSet) {
        sets.removeAll { it.id == set.id }
    }
}
