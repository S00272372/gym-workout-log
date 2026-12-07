package com.example.gymlog.data

//how many suggestions are shown under the exercise field
const val MAX_SUGGESTIONS = 4

//picks the past exercise names that match what is typed
//an exact match is left out because there is nothing left to suggest
fun filterSuggestions(
    names: List<String>,
    typed: String,
    limit: Int = MAX_SUGGESTIONS
): List<String> {
    val text = typed.trim()
    return names
        .distinctBy { it.lowercase() }
        .filter { !it.equals(text, ignoreCase = true) && it.contains(text, ignoreCase = true) }
        .take(limit)
}
