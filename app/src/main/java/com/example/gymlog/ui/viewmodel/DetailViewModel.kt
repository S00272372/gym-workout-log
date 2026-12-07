package com.example.gymlog.ui.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gymlog.data.ExerciseRecord
import com.example.gymlog.data.WorkoutRepository
import com.example.gymlog.data.WorkoutWithSets
import com.example.gymlog.data.personalRecords
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

//workout is null while loading and after the workout has been deleted
data class DetailUiState(
    val workout: WorkoutWithSets? = null,
    val isLoading: Boolean = true,
    val records: List<ExerciseRecord> = emptyList()
)

class DetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: WorkoutRepository
) : ViewModel() {

    //the id comes from the route Detail/{workoutId}
    private val workoutId: Long = checkNotNull(savedStateHandle.get<Long>("workoutId"))

    //room emits again after every change so an edit shows up here without any extra code
    //the records need every set ever logged so two flows are combined into one state
    val uiState: StateFlow<DetailUiState> = combine(
        repository.observeWorkoutWithSets(workoutId),
        repository.sets
    ) { details, allSets ->
        DetailUiState(
            workout = details,
            isLoading = false,
            records = details?.let { personalRecords(it.workout.id, it.sets, allSets) }
                ?: emptyList()
        )
    }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = DetailUiState()
        )

    //delete first and leave the screen after, otherwise the viewmodel is cleared before the delete finishes
    fun deleteWorkout(onDeleted: () -> Unit) {
        val current = uiState.value.workout?.workout ?: return
        viewModelScope.launch {
            repository.deleteWorkout(current)
            onDeleted()
        }
    }

    //copies this workout as a new one for today, the guard stops a double tap from making two copies
    private var repeating = false

    fun repeatWorkout(onRepeated: (Long) -> Unit) {
        val current = uiState.value.workout ?: return
        if (repeating) return
        repeating = true
        viewModelScope.launch {
            val newId = repository.repeatWorkout(current)
            repeating = false
            onRepeated(newId)
        }
    }
}