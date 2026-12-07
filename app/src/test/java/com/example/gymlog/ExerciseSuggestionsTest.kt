package com.example.gymlog

import com.example.gymlog.data.filterSuggestions
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

//local unit test for the suggestion filter, it is plain kotlin so no phone is needed
class ExerciseSuggestionsTest {

    private val names = listOf("Bench press", "Deadlift", "Squat", "Squat jump")

    @Test
    fun typedText_matchesNamesIgnoringCase() {
        assertEquals(listOf("Bench press"), filterSuggestions(names, "BEN"))
    }

    @Test
    fun exactMatch_isLeftOut() {
        assertEquals(listOf("Squat jump"), filterSuggestions(names, "squat"))
    }

    @Test
    fun blankText_showsTheFirstFourNames() {
        val many = listOf("A", "B", "C", "D", "E", "F")

        assertEquals(listOf("A", "B", "C", "D"), filterSuggestions(many, ""))
    }

    @Test
    fun noMatch_returnsNothing() {
        assertTrue(filterSuggestions(names, "curl").isEmpty())
    }

    @Test
    fun sameNameInTwoCases_isShownOnce() {
        assertEquals(1, filterSuggestions(listOf("Bench press", "bench press"), "ben").size)
    }
}
