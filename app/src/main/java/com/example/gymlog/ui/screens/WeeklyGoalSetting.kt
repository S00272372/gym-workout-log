package com.example.gymlog.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.gymlog.R

//minus and plus buttons around the number of workouts per week, between 1 and 7
@Composable
fun WeeklyGoalSetting(
    goal: Int,
    onGoalChange: (Int) -> Unit
) {
    val decrease = stringResource(R.string.goal_decrease)
    val increase = stringResource(R.string.goal_increase)

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = stringResource(R.string.goal_per_week, goal),
            style = MaterialTheme.typography.bodyLarge
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = { onGoalChange(goal - 1) },
                enabled = goal > 1,
                modifier = Modifier.semantics { contentDescription = decrease }
            ) {
                Text("-")
            }
            OutlinedButton(
                onClick = { onGoalChange(goal + 1) },
                enabled = goal < 7,
                modifier = Modifier.semantics { contentDescription = increase }
            ) {
                Text("+")
            }
        }
    }
}
