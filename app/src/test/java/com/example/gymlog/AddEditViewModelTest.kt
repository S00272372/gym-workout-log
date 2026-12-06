package com.example.gymlog

import androidx.lifecycle.SavedStateHandle
import com.example.gymlog.data.WorkoutRepository
import com.example.gymlog.ui.viewmodel.AddEditViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

//local unit test of the add form, an empty saved state handle means a new workout
class AddEditViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val dao = FakeWorkoutDao()
    private val viewModel = AddEditViewModel(SavedStateHandle(), WorkoutRepository(dao))

    @Test
    fun addSet_withBlankExercise_showsError() {
        viewModel.onNewRepsChange("8")

        viewModel.onAddSet()

        assertTrue(viewModel.uiState.value.setError)
        assertEquals(0, viewModel.uiState.value.sets.size)
    }

    @Test
    fun addSet_withValidInput_addsTheSetAndClearsTheFields() {
        viewModel.onNewExerciseChange("Bench press")
        viewModel.onNewRepsChange("8")
        viewModel.onNewWeightChange("60")

        viewModel.onAddSet()

        val state = viewModel.uiState.value
        assertFalse(state.setError)
        assertEquals(1, state.sets.size)
        assertEquals(8, state.sets[0].reps)
        assertEquals(60.0, state.sets[0].weightKg, 0.0)
        assertEquals("", state.newExercise)
    }

    @Test
    fun save_withBlankName_showsErrorAndSavesNothing() {
        var saved = false

        viewModel.save { saved = true }

        assertTrue(viewModel.uiState.value.nameError)
        assertFalse(saved)
        assertEquals(0, dao.workouts.size)
    }

    @Test
    fun save_withNameAndSet_storesWorkoutAndSet() {
        viewModel.onNameChange("Push day")
        viewModel.onNewExerciseChange("Bench press")
        viewModel.onNewRepsChange("8")
        viewModel.onAddSet()
        var saved = false

        viewModel.save { saved = true }

        assertTrue(saved)
        assertEquals(1, dao.workouts.size)
        assertEquals("Push day", dao.workouts[0].name)
        assertEquals(1, dao.sets.size)
    }
}