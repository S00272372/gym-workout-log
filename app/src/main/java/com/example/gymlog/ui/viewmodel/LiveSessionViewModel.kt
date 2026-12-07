package com.example.gymlog.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.gymlog.data.ExerciseSet
import com.example.gymlog.data.Workout
import com.example.gymlog.data.WorkoutRepository
import com.example.gymlog.sensors.RepDetector
import com.example.gymlog.sensors.SensorSource
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

//below this many lux the room counts as dim
const val DIM_LUX_LIMIT = 50

//used when the user finishes a session without typing a name
private const val DEFAULT_WORKOUT_NAME = "Live session"

//the rest lengths in seconds the user can pick between sets
val REST_OPTIONS_SECONDS = listOf(60, 90, 120)

//the state of the live session and the screen only draws this and it never changes it directly
data class LiveSessionUiState(
    val workoutName: String = "",
    val exercise: String = "",
    val weight: String = "",
    val reps: Int = 0,
    val sets: List<SetDraft> = emptyList(),
    val setError: Boolean = false,
    val accelerometerAvailable: Boolean = true,
    val lightAvailable: Boolean = true,
    val acceleration: Float? = null,   //null until the first reading arrives
    val lux: Int? = null,              //null until the first reading arrives
    val isSaving: Boolean = false,
    val restLengthSeconds: Int = REST_OPTIONS_SECONDS[1],
    val restSecondsLeft: Int = 0,        //0 when no rest is running
    val restFinishedCount: Int = 0       //goes up by one every time a rest ends so the screen can vibrate
) {
    val isDim: Boolean get() = lux != null && lux < DIM_LUX_LIMIT
}

class LiveSessionViewModel(
    private val repository: WorkoutRepository,
    private val sensors: SensorSource,
    //the tests pass a detector without a minimum gap
    private val detector: RepDetector = RepDetector()
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        LiveSessionUiState(
            accelerometerAvailable = sensors.accelerometerAvailable,
            lightAvailable = sensors.lightAvailable
        )
    )
    val uiState: StateFlow<LiveSessionUiState> = _uiState.asStateFlow()

    //the names of past exercises for the suggestions under the exercise field
    val exerciseNames: StateFlow<List<String>> = repository.exerciseNames.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    private var accelerometerJob: Job? = null
    private var lightJob: Job? = null
    private var restJob: Job? = null

    //called when the screen becomes visible, a sensor that does not exist is simply never started
    fun startSensors() {
        if (accelerometerJob == null && sensors.accelerometerAvailable) {
            accelerometerJob = viewModelScope.launch {
                sensors.accelerometerMagnitude().collect { magnitude ->
                    val counted = detector.onSample(magnitude, System.currentTimeMillis())
                    //one decimal is enough to show and it avoids a redraw on every tiny change
                    val shown = (magnitude * 10).roundToInt() / 10f
                    _uiState.update {
                        it.copy(
                            acceleration = shown,
                            reps = if (counted) it.reps + 1 else it.reps
                        )
                    }
                }
            }
        }
        if (lightJob == null && sensors.lightAvailable) {
            lightJob = viewModelScope.launch {
                sensors.lightLevel()
                    .map { it.roundToInt() }
                    .distinctUntilChanged()
                    .collect { lux -> _uiState.update { it.copy(lux = lux) } }
            }
        }
    }

    //called when the screen is no longer visible so the sensors do not drain the battery
    fun stopSensors() {
        accelerometerJob?.cancel()
        accelerometerJob = null
        lightJob?.cancel()
        lightJob = null
    }

    override fun onCleared() {
        stopSensors()
        restJob?.cancel()
    }

    //events from the screen
    fun onWorkoutNameChange(value: String) {
        _uiState.update { it.copy(workoutName = value) }
    }

    fun onExerciseChange(value: String) {
        _uiState.update { it.copy(exercise = value, setError = false) }
    }

    fun onWeightChange(value: String) {
        _uiState.update { it.copy(weight = value, setError = false) }
    }

    //the buttons fix a missed or extra rep and are the way to count when there is no accelerometer
    fun onRepPlus() {
        _uiState.update { it.copy(reps = it.reps + 1, setError = false) }
    }

    fun onRepMinus() {
        _uiState.update { it.copy(reps = (it.reps - 1).coerceAtLeast(0)) }
    }

    //rest timer, the length is used from the next logged set on
    fun onRestLengthChange(seconds: Int) {
        _uiState.update { it.copy(restLengthSeconds = seconds) }
    }

    fun onSkipRest() {
        restJob?.cancel()
        restJob = null
        _uiState.update { it.copy(restSecondsLeft = 0) }
    }

    //counts down one second at a time and tells the screen when it reaches zero
    private fun startRest() {
        restJob?.cancel()
        restJob = viewModelScope.launch {
            _uiState.update { it.copy(restSecondsLeft = it.restLengthSeconds) }
            while (_uiState.value.restSecondsLeft > 0) {
                delay(1000)
                _uiState.update { it.copy(restSecondsLeft = it.restSecondsLeft - 1) }
            }
            _uiState.update { it.copy(restFinishedCount = it.restFinishedCount + 1) }
        }
    }

    //turns the counted reps into a set and starts counting again
    fun onLogSet() {
        val s = _uiState.value
        //an empty weight is allowed and counts as 0 for bodyweight exercises
        val weight = if (s.weight.isBlank()) 0.0 else s.weight.toDoubleOrNull()
        if (s.exercise.isBlank() || s.reps <= 0 || weight == null) {
            _uiState.update { it.copy(setError = true) }
            return
        }
        _uiState.update {
            it.copy(
                sets = it.sets + SetDraft(s.exercise.trim(), s.reps, weight),
                reps = 0,
                setError = false
            )
        }
        detector.reset()
        startRest()
    }

    //saves the workout and its sets, a session without sets saves nothing
    fun onFinish(onFinished: () -> Unit) {
        val s = _uiState.value
        if (s.isSaving) return
        if (s.sets.isEmpty()) {
            onFinished()
            return
        }
        _uiState.update { it.copy(isSaving = true) }
        viewModelScope.launch {
            val workoutId = repository.addWorkout(
                Workout(
                    name = s.workoutName.trim().ifBlank { DEFAULT_WORKOUT_NAME },
                    dateMillis = System.currentTimeMillis()
                )
            )
            s.sets.forEach { draft ->
                repository.addSet(
                    ExerciseSet(
                        workoutId = workoutId,
                        exerciseName = draft.exerciseName,
                        reps = draft.reps,
                        weightKg = draft.weightKg
                    )
                )
            }
            onFinished()
        }
    }
}