package com.example.gymlog

import androidx.activity.ComponentActivity
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.navigation.compose.ComposeNavigator
import androidx.navigation.testing.TestNavHostController
import com.example.gymlog.ui.theme.GymLogTheme
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test

//instrumented test that clicks through the real app with a test nav controller
//it only navigates so it does not change any workout in the database
class NavigationTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<ComponentActivity>()

    private lateinit var navController: TestNavHostController

    @Before
    fun setUp() {
        composeTestRule.setContent {
            navController = TestNavHostController(LocalContext.current)
            navController.navigatorProvider.addNavigator(ComposeNavigator())
            GymLogTheme(darkTheme = false) {
                GymLogApp(navController = navController)
            }
        }
    }

    private fun currentRoute(): String? = navController.currentBackStackEntry?.destination?.route

    private fun text(id: Int): String = composeTestRule.activity.getString(id)

    @Test
    fun appStartsOnHome() {
        assertEquals(GymLogScreen.Home.name, currentRoute())
    }

    @Test
    fun startWorkoutButton_opensLiveSession() {
        composeTestRule.onNodeWithText(text(R.string.start_workout)).performClick()
        composeTestRule.waitForIdle()

        assertEquals(GymLogScreen.LiveSession.name, currentRoute())
    }

    @Test
    fun historyTab_opensHistory() {
        composeTestRule.onNodeWithText(text(R.string.nav_history)).performClick()
        composeTestRule.waitForIdle()

        assertEquals(GymLogScreen.History.name, currentRoute())
    }

    @Test
    fun settingsTab_opensSettings() {
        composeTestRule.onNodeWithText(text(R.string.nav_settings)).performClick()
        composeTestRule.waitForIdle()

        assertEquals(GymLogScreen.Settings.name, currentRoute())
    }
}