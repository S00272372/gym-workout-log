package com.example.gymlog

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.room.Room
import androidx.test.platform.app.InstrumentationRegistry
import com.example.gymlog.data.GymLogDatabase
import com.example.gymlog.data.WorkoutRepository
import com.example.gymlog.sensors.SensorSource
import com.example.gymlog.ui.screens.LiveSessionScreen
import com.example.gymlog.ui.theme.GymLogTheme
import com.example.gymlog.ui.viewmodel.LiveSessionViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flowOf
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test

//compose ui test of the live session screen with a fake sensor and a temporary in memory database
//so the real workouts on the emulator are never touched
class LiveSessionScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private lateinit var database: GymLogDatabase

    //a device with no sensors at all
    private val noSensors = object : SensorSource {
        override val accelerometerAvailable = false
        override val lightAvailable = false
        override fun accelerometerMagnitude(): Flow<Float> = emptyFlow()
        override fun lightLevel(): Flow<Float> = emptyFlow()
    }

    //a device that only has a light sensor and reports a dark room
    private val dimRoom = object : SensorSource {
        override val accelerometerAvailable = false
        override val lightAvailable = true
        override fun accelerometerMagnitude(): Flow<Float> = emptyFlow()
        override fun lightLevel(): Flow<Float> = flowOf(10f)
    }

    @Before
    fun createDatabase() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        database = Room.inMemoryDatabaseBuilder(context, GymLogDatabase::class.java)
            .allowMainThreadQueries()
            .build()
    }

    @After
    fun closeDatabase() {
        database.close()
    }

    private fun text(id: Int): String =
        InstrumentationRegistry.getInstrumentation().targetContext.getString(id)

    private fun showScreen(sensors: SensorSource) {
        val viewModel = LiveSessionViewModel(WorkoutRepository(database.workoutDao()), sensors)
        composeTestRule.setContent {
            GymLogTheme(darkTheme = false) {
                LiveSessionScreen(onFinishSession = {}, viewModel = viewModel)
            }
        }
    }

    @Test
    fun withoutSensors_showsTheFallbackMessages() {
        showScreen(noSensors)

        composeTestRule.onNodeWithText(text(R.string.live_accelerometer_unavailable)).assertExists()
        composeTestRule.onNodeWithText(text(R.string.live_light_unavailable)).assertExists()
    }

    @Test
    fun plusRepButton_increasesTheCounter() {
        showScreen(noSensors)

        composeTestRule.onNodeWithText(text(R.string.live_plus_rep)).performClick()

        composeTestRule.onNodeWithText("1").assertExists()
    }

    @Test
    fun dimRoom_showsTheDimHint() {
        showScreen(dimRoom)
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText(text(R.string.live_light_dim)).assertExists()
    }
}