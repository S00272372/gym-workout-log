package com.example.gymlog.ui.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gymlog.data.WorkoutRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

//saveFailed is true after a photo could not be written to storage
data class CameraUiState(
    val saveFailed: Boolean = false
)

class CameraViewModel(
    savedStateHandle: SavedStateHandle,
    private val repository: WorkoutRepository
) : ViewModel() {

    //the id comes from the route Camera
    private val workoutId: Long = checkNotNull(savedStateHandle.get<Long>("workoutId"))

    private val _uiState = MutableStateFlow(CameraUiState())
    val uiState: StateFlow<CameraUiState> = _uiState.asStateFlow()

    //clears an old error when the user tries again
    fun onCaptureStarted() {
        _uiState.update { it.copy(saveFailed = false) }
    }

    fun onPhotoFailed() {
        _uiState.update { it.copy(saveFailed = true) }
    }

    //stores the photo location in the workout row and leaves the screen after the update
    fun onPhotoSaved(photoUri: String, onDone: () -> Unit) {
        viewModelScope.launch {
            val workout = repository.getWorkout(workoutId)
            if (workout != null) {
                repository.updateWorkout(workout.copy(photoUri = photoUri))
            }
            onDone()
        }
    }
}