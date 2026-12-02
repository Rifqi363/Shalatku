package com.example.shalatku

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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

// HW13. Stateless: shows Loading / Success / Error and reports taps on Refresh and Retry.
// Rows reuse PrayerCard, so the list looks and reads like the rest of Home.
@Composable
fun PrayerTimesSection(
    state: PrayerTimesUiState,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier,
    title: String = "Prayer times"
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(title, style = MaterialTheme.typography.titleMedium)

        when (state) {
            PrayerTimesUiState.Loading -> {
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
            is PrayerTimesUiState.Success -> {
                state.times.forEach { prayer ->
                    PrayerCard(prayer)
                }
                OutlinedButton(onClick = onRefresh) { Text("Refresh") }
            }
            is PrayerTimesUiState.Error -> {
                Text(state.message, color = MaterialTheme.colorScheme.error)
                Button(onClick = onRefresh) { Text("Retry") }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PrayerTimesSectionLoadingPreview() {
    ShalatkuTheme {
        PrayerTimesSection(state = PrayerTimesUiState.Loading, onRefresh = {})
    }
}

@Preview(showBackground = true)
@Composable
fun PrayerTimesSectionSuccessPreview() {
    ShalatkuTheme {
        PrayerTimesSection(
            state = PrayerTimesUiState.Success(samplePrayers),
            onRefresh = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
fun PrayerTimesSectionErrorPreview() {
    ShalatkuTheme {
        PrayerTimesSection(
            state = PrayerTimesUiState.Error("Gagal memuat jadwal salat. Coba lagi."),
            onRefresh = {}
        )
    }
}
