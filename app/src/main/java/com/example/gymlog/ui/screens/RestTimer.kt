package com.example.gymlog.ui.screens

import android.content.Context
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.gymlog.R
import com.example.gymlog.ui.viewmodel.REST_OPTIONS_SECONDS

//rest timer card, the chips pick the length and the countdown runs after every logged set
@Composable
fun RestTimerCard(
    secondsLeft: Int,
    lengthSeconds: Int,
    finishedOnce: Boolean,
    onLengthChange: (Int) -> Unit,
    onSkip: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = stringResource(R.string.live_rest_title),
                style = MaterialTheme.typography.titleMedium
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                REST_OPTIONS_SECONDS.forEach { seconds ->
                    FilterChip(
                        selected = seconds == lengthSeconds,
                        onClick = { onLengthChange(seconds) },
                        label = { Text(stringResource(R.string.live_rest_option, seconds)) }
                    )
                }
            }
            //talkback reads the countdown change and the end of the rest
            if (secondsLeft > 0) {
                Text(
                    text = stringResource(R.string.live_rest_left, secondsLeft),
                    style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
                )
                OutlinedButton(onClick = onSkip) {
                    Text(stringResource(R.string.live_rest_skip))
                }
            } else if (finishedOnce) {
                Text(
                    text = stringResource(R.string.live_rest_done),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
                )
            }
        }
    }
}

//one short buzz when the rest is over
fun vibrateOnce(context: Context) {
    val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator ?: return
    vibrator.vibrate(VibrationEffect.createOneShot(600, VibrationEffect.DEFAULT_AMPLITUDE))
}
