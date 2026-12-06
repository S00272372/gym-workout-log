package com.example.gymlog

import com.example.gymlog.data.WorkoutRepository
import com.example.gymlog.sensors.RepDetector
import com.example.gymlog.ui.viewmodel.LiveSessionViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

//local unit test the viewmodel gets a fake dao and a fake sensor so no phone is needed
class LiveSessionViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val dao = FakeWorkoutDao()

    //the detector has no minimum gap here because the fake sensor sends all its values at once
    private fun createViewModel(sensors: FakeSensorSource) = LiveSessionViewModel(
        repository = WorkoutRepository(dao),
        sensors = sensors,
        detector = RepDetector(minGapMillis = 0L)
    )

    @Test
    fun accelerometerPeaks_increaseTheRepCount() {
        val viewModel = createViewModel(
            FakeSensorSource(accelerometerValues = listOf(9.8f, 15f, 9.8f, 15f, 9.8f))
        )

        viewModel.startSensors()

        assertEquals(2, viewModel.uiState.value.reps)
    }

    @Test
    fun dimAndBrightLight_changeTheHint() {
        val dim = createViewModel(FakeSensorSource(lightValues = listOf(10f)))
        val bright = createViewModel(FakeSensorSource(lightValues = listOf(300f)))

        dim.startSensors()
        bright.startSensors()

        assertEquals(10, dim.uiState.value.lux)
        assertTrue(dim.uiState.value.isDim)
        assertFalse(bright.uiState.value.isDim)
    }

    @Test
    fun withoutSensors_flagsAreOffAndButtonsStillWork() {
        val viewModel = createViewModel(
            FakeSensorSource(accelerometerAvailable = false, lightAvailable = false)
        )

        viewModel.startSensors()
        viewModel.onRepPlus()

        val state = viewModel.uiState.value
        assertFalse(state.accelerometerAvailable)
        assertFalse(state.lightAvailable)
        assertNull(state.acceleration)
        assertNull(state.lux)
        assertEquals(1, state.reps)
    }

    @Test
    fun minusButton_neverGoesBelowZero() {
        val viewModel = createViewModel(FakeSensorSource())

        viewModel.onRepMinus()

        assertEquals(0, viewModel.uiState.value.reps)
    }

    @Test
    fun logSet_withoutReps_showsErrorAndAddsNothing() {
        val viewModel = createViewModel(FakeSensorSource())
        viewModel.onExerciseChange("Bench press")

        viewModel.onLogSet()

        assertTrue(viewModel.uiState.value.setError)
        assertEquals(0, viewModel.uiState.value.sets.size)
    }

    @Test
    fun logSetThenFinish_savesWorkoutWithItsSet() {
        val viewModel = createViewModel(FakeSensorSource())
        viewModel.onWorkoutNameChange("Chest day")
        viewModel.onExerciseChange("Bench press")
        viewModel.onWeightChange("60")
        repeat(3) { viewModel.onRepPlus() }

        viewModel.onLogSet()

        //the counter starts again after a set is logged
        assertEquals(0, viewModel.uiState.value.reps)
        assertEquals(1, viewModel.uiState.value.sets.size)

        var finished = false
        viewModel.onFinish { finished = true }

        assertTrue(finished)
        assertEquals(1, dao.workouts.size)
        assertEquals("Chest day", dao.workouts[0].name)
        assertEquals(1, dao.sets.size)
        assertEquals(3, dao.sets[0].reps)
        assertEquals(60.0, dao.sets[0].weightKg, 0.0)
        assertEquals(dao.workouts[0].id, dao.sets[0].workoutId)
    }

    @Test
    fun finishWithoutSets_savesNothing() {
        val viewModel = createViewModel(FakeSensorSource())

        var finished = false
        viewModel.onFinish { finished = true }

        assertTrue(finished)
        assertEquals(0, dao.workouts.size)
    }
}