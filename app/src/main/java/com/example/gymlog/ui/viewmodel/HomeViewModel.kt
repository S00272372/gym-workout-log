package com.example.gymlog.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gymlog.data.SettingsRepository
import com.example.gymlog.data.StatsCalculator
import com.example.gymlog.data.Workout
import com.example.gymlog.data.WorkoutRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate
import java.time.ZoneId

//everything the home screen needs to draw itself
data class HomeUiState(
    val recentWorkouts: List<Workout> = emptyList(),
    val workoutsThisWeek: Int = 0,
    val weeklyGoal: Int = 3,
    val setsThisWeek: Int = 0,
    val volumeThisWeekKg: Double = 0.0,
    val dayVolumesKg: List<Double> = List(7) { 0.0 },
    val todayIndex: Int = 0,
    val streakDays: Int = 0
)

class HomeViewModel(
    repository: WorkoutRepository,
    settings: SettingsRepository
) : ViewModel() {

    //three flows are combined into one state, when a workout, a set or the goal
    //changes the numbers are calculated again and the screen redraws by itself
    val uiState: StateFlow<HomeUiState> = combine(
        repository.workouts,
        repository.sets,
        settings.weeklyGoal
    ) { workouts, sets, goal ->
        val stats = StatsCalculator.compute(workouts, sets, LocalDate.now(), ZoneId.systemDefault())
        HomeUiState(
            recentWorkouts = workouts.take(3),
            workoutsThisWeek = stats.workoutsThisWeek,
            weeklyGoal = goal,
            setsThisWeek = stats.setsThisWeek,
            volumeThisWeekKg = stats.volumeThisWeekKg,
            dayVolumesKg = stats.dayVolumesKg,
            todayIndex = stats.todayIndex,
            streakDays = stats.streakDays
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HomeUiState()
    )
}
