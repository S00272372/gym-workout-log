package com.example.gymlog.data

//the heaviest weight lifted for one exercise
//isNewRecord is true when this workout beat every earlier workout
data class ExerciseRecord(
    val exerciseName: String,
    val bestKg: Double,
    val isNewRecord: Boolean
)

//personal records for the exercises of one workout, plain kotlin so it is easy to test
//an exercise without a weight, like push ups, has no record and is left out
fun personalRecords(
    workoutId: Long,
    workoutSets: List<ExerciseSet>,
    allSets: List<ExerciseSet>
): List<ExerciseRecord> {
    return workoutSets
        .map { it.exerciseName.trim() }
        .distinctBy { it.lowercase() }
        .mapNotNull { name ->
            val thisBest = workoutSets
                .filter { it.exerciseName.trim().equals(name, ignoreCase = true) }
                .maxOf { it.weightKg }
            if (thisBest <= 0.0) return@mapNotNull null
            val earlierBest = allSets
                .filter { it.workoutId != workoutId && it.exerciseName.trim().equals(name, ignoreCase = true) }
                .maxOfOrNull { it.weightKg }
            ExerciseRecord(
                exerciseName = name,
                bestKg = maxOf(thisBest, earlierBest ?: 0.0),
                isNewRecord = earlierBest != null && thisBest > earlierBest
            )
        }
}
