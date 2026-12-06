package com.example.gymlog.ui.viewmodel

import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.gymlog.GymLogApplication
import com.example.gymlog.sensors.AndroidSensorSource

//builds every viewmodel and gives it the shared repository from GymLogApplication
object AppViewModelProvider {
    val Factory = viewModelFactory {
        initializer {
            HomeViewModel(
                gymLogApplication().workoutRepository,
                gymLogApplication().settingsRepository
            )
        }
        initializer { HistoryViewModel(gymLogApplication().workoutRepository) }
        initializer {
            SettingsViewModel(
                gymLogApplication().settingsRepository,
                gymLogApplication().reminderScheduler
            )
        }
        initializer {
            LiveSessionViewModel(
                gymLogApplication().workoutRepository,
                AndroidSensorSource(gymLogApplication())
            )
        }
        //the saved state handle holds the navigation arguments such as workoutId
        initializer {
            DetailViewModel(this.createSavedStateHandle(), gymLogApplication().workoutRepository)
        }
        initializer {
            AddEditViewModel(this.createSavedStateHandle(), gymLogApplication().workoutRepository)
        }
        initializer {
            CameraViewModel(this.createSavedStateHandle(), gymLogApplication().workoutRepository)
        }
    }
}

//finds the GymLogApplication object inside the viewmodel creation extras
fun CreationExtras.gymLogApplication(): GymLogApplication =
    this[AndroidViewModelFactory.APPLICATION_KEY] as GymLogApplication