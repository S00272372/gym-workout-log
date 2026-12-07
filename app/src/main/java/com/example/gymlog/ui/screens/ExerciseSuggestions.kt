package com.example.gymlog.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.gymlog.data.filterSuggestions

//chips with the names of past exercises, tapping one fills the exercise field
@Composable
fun ExerciseSuggestions(
    names: List<String>,
    typed: String,
    onPick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val shown = filterSuggestions(names, typed)
    if (shown.isEmpty()) return
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        shown.forEach { name ->
            SuggestionChip(
                onClick = { onPick(name) },
                label = { Text(name) }
            )
        }
    }
}
