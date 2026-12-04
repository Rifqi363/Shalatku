package com.example.shalatku

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.shalatku.ui.theme.ShalatkuTheme
import kotlin.math.roundToInt

// Stateless: shows the list, the loading / error / reminder state, and reports the three taps.
@Composable
fun PrayerTimesSection(
    prayers: List<Prayer>,
    isLoading: Boolean,
    errorMessage: String?,
    reminder: String?,
    onLoad: () -> Unit,
    onLoadWithError: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
    title: String = "Prayer times",
    qiblaDirection: Double? = null
) {
    val buttonPadding = PaddingValues(horizontal = 8.dp)
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(title, style = MaterialTheme.typography.titleMedium)

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            // Load stays enabled while loading: a second tap cancels the first load.
            Button(onClick = onLoad, modifier = Modifier.weight(1f), contentPadding = buttonPadding) {
                Text("Load")
            }
            Button(onClick = onLoadWithError, modifier = Modifier.weight(1f), contentPadding = buttonPadding) {
                Text("Load (fail)")
            }
            OutlinedButton(
                onClick = onCancel,
                enabled = isLoading,
                modifier = Modifier.weight(1f),
                contentPadding = buttonPadding
            ) {
                Text("Cancel")
            }
        }

        if (isLoading) {
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }
        errorMessage?.let { msg ->
            Text("Error: $msg", color = MaterialTheme.colorScheme.error)
        }
        reminder?.let { r ->
            Text(r, style = MaterialTheme.typography.bodySmall)
        }
        qiblaDirection?.let { degrees ->
            Text(
                "Qibla direction: ${degrees.roundToInt()}° from true North",
                style = MaterialTheme.typography.bodySmall
            )
        }

        prayers.forEach { prayer -> PrayerCard(prayer) }
    }
}

@Preview(showBackground = true)
@Composable
fun PrayerTimesSectionPreview() {
    ShalatkuTheme {
        PrayerTimesSection(
            prayers = samplePrayers, isLoading = false, errorMessage = null,
            reminder = "Reminder: sample", onLoad = {}, onLoadWithError = {}, onCancel = {},
            qiblaDirection = 295.0
        )
    }
}

@Preview(showBackground = true)
@Composable
fun PrayerTimesSectionLoadingPreview() {
    ShalatkuTheme {
        PrayerTimesSection(
            prayers = samplePrayers, isLoading = true, errorMessage = null,
            reminder = null, onLoad = {}, onLoadWithError = {}, onCancel = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun PrayerTimesSectionErrorPreview() {
    ShalatkuTheme {
        PrayerTimesSection(
            prayers = samplePrayers, isLoading = false, errorMessage = "No connection",
            reminder = null, onLoad = {}, onLoadWithError = {}, onCancel = {}
        )
    }
}