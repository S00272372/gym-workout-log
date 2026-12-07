package com.example.gymlog.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.gymlog.R
import com.example.gymlog.ui.viewmodel.AppViewModelProvider
import com.example.gymlog.ui.viewmodel.LiveSessionUiState
import com.example.gymlog.ui.viewmodel.LiveSessionViewModel

@Composable
fun LiveSessionScreen(
    onFinishSession: () -> Unit,
    modifier: Modifier = Modifier,
    isWide: Boolean = false,
    viewModel: LiveSessionViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val uiState by viewModel.uiState.collectAsState()

    //the sensors only run while the screen is visible
    LifecycleEventEffect(Lifecycle.Event.ON_START) { viewModel.startSensors() }
    LifecycleEventEffect(Lifecycle.Event.ON_STOP) { viewModel.stopSensors() }

    //one buzz every time a rest ends, the saved count stops a second buzz after a rotation
    val context = LocalContext.current
    var buzzedCount by rememberSaveable { mutableIntStateOf(uiState.restFinishedCount) }
    LaunchedEffect(uiState.restFinishedCount) {
        if (uiState.restFinishedCount > buzzedCount) {
            vibrateOnce(context)
        }
        buzzedCount = uiState.restFinishedCount
    }

    if (isWide) {
        //wide window: sensors on the left and the set form on the right
        Row(
            modifier = modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                SensorPanel(uiState, viewModel)
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                SetPanel(uiState, viewModel, onFinishSession)
            }
        }
    } else {
        //compact window: everything in one scrolling column
        Column(
            modifier = modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            SensorPanel(uiState, viewModel)
            SetPanel(uiState, viewModel, onFinishSession)
        }
    }
}

//rep counter, live accelerometer reading and the light hint
@Composable
private fun SensorPanel(uiState: LiveSessionUiState, viewModel: LiveSessionViewModel) {
    Text(
        text = stringResource(R.string.live_reps_title),
        style = MaterialTheme.typography.titleMedium
    )
    Text(
        text = uiState.reps.toString(),
        style = MaterialTheme.typography.displayLarge,
        //talkback reads the new number out every time a rep is counted
        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
    )
    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        OutlinedButton(onClick = viewModel::onRepMinus) {
            Text(stringResource(R.string.live_minus_rep))
        }
        Button(onClick = viewModel::onRepPlus) {
            Text(stringResource(R.string.live_plus_rep))
        }
    }

    //accelerometer reading or the reason there is none
    if (!uiState.accelerometerAvailable) {
        Text(
            text = stringResource(R.string.live_accelerometer_unavailable),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.error
        )
    } else if (uiState.acceleration == null) {
        Text(
            text = stringResource(R.string.live_accelerometer_waiting),
            style = MaterialTheme.typography.bodyMedium
        )
    } else {
        Text(
            text = stringResource(R.string.live_accelerometer_reading, uiState.acceleration),
            style = MaterialTheme.typography.bodyMedium
        )
    }

    //the card turns red when the room is dim
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (uiState.isDim) {
                MaterialTheme.colorScheme.errorContainer
            } else {
                MaterialTheme.colorScheme.secondaryContainer
            }
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (!uiState.lightAvailable) {
                Text(
                    text = stringResource(R.string.live_light_unavailable),
                    style = MaterialTheme.typography.bodyLarge
                )
            } else if (uiState.lux == null) {
                Text(
                    text = stringResource(R.string.live_light_waiting),
                    style = MaterialTheme.typography.bodyLarge
                )
            } else {
                Text(
                    text = stringResource(R.string.live_light_reading, uiState.lux),
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = stringResource(
                        if (uiState.isDim) R.string.live_light_dim else R.string.live_light_ok
                    ),
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }
    }
}

//form for the next set, the list of logged sets and the finish button
@Composable
private fun SetPanel(
    uiState: LiveSessionUiState,
    viewModel: LiveSessionViewModel,
    onFinishSession: () -> Unit
) {
    val exerciseNames by viewModel.exerciseNames.collectAsState()
    OutlinedTextField(
        value = uiState.workoutName,
        onValueChange = viewModel::onWorkoutNameChange,
        label = { Text(stringResource(R.string.workout_name_label)) },
        singleLine = true,
        modifier = Modifier.fillMaxWidth()
    )
    OutlinedTextField(
        value = uiState.exercise,
        onValueChange = viewModel::onExerciseChange,
        label = { Text(stringResource(R.string.exercise_label)) },
        singleLine = true,
        isError = uiState.setError,
        supportingText = {
            if (uiState.setError) {
                Text(stringResource(R.string.live_set_error))
            }
        },
        modifier = Modifier.fillMaxWidth()
    )
    ExerciseSuggestions(
        names = exerciseNames,
        typed = uiState.exercise,
        onPick = viewModel::onExerciseChange
    )
    OutlinedTextField(
        value = uiState.weight,
        onValueChange = viewModel::onWeightChange,
        label = { Text(stringResource(R.string.weight_label)) },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        modifier = Modifier.fillMaxWidth()
    )
    Button(
        onClick = viewModel::onLogSet,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(stringResource(R.string.live_log_set))
    }
    RestTimerCard(
        secondsLeft = uiState.restSecondsLeft,
        lengthSeconds = uiState.restLengthSeconds,
        finishedOnce = uiState.restFinishedCount > 0,
        onLengthChange = viewModel::onRestLengthChange,
        onSkip = viewModel::onSkipRest
    )

    Text(
        text = stringResource(R.string.sets_title),
        style = MaterialTheme.typography.titleMedium,
        modifier = Modifier.semantics { heading() }
    )
    if (uiState.sets.isEmpty()) {
        Text(
            text = stringResource(R.string.no_sets),
            style = MaterialTheme.typography.bodyLarge
        )
    } else {
        uiState.sets.forEach { set ->
            Text(
                text = stringResource(
                    R.string.set_summary,
                    set.exerciseName,
                    set.reps,
                    set.weightKg.toString()
                ),
                style = MaterialTheme.typography.bodyLarge
            )
        }
    }

    Button(
        onClick = { viewModel.onFinish(onFinishSession) },
        enabled = !uiState.isSaving,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(stringResource(R.string.finish_session))
    }
}