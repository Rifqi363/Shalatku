package com.example.shalatku

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.shalatku.ui.theme.ShalatkuTheme

// Stateless. `expanded` is an M11 detail: false = one column, true = list + Qibla placeholder.
// `days[0]` is today when the app passes upcomingDays().
@Composable
fun HomeScreen(
    prayers: List<Prayer>,
    isLoading: Boolean,
    errorMessage: String?,
    reminder: String?,
    selectedDay: Int,
    onSelectDay: (Int) -> Unit,
    onLoad: () -> Unit,
    onLoadWithError: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
    days: List<DayLabel> = sampleDays,
    expanded: Boolean = false,
    qiblaDirection: Double? = null
) {
    if (expanded) {
        Row(modifier) {
            PrayerList(
                prayers, isLoading, errorMessage, reminder, qiblaDirection, days, selectedDay,
                onSelectDay, onLoad, onLoadWithError, onCancel, Modifier.weight(1f)
            )
            QiblaPlaceholder(Modifier.weight(1f).fillMaxHeight().padding(16.dp))
        }
    } else {
        PrayerList(
            prayers, isLoading, errorMessage, reminder, qiblaDirection, days, selectedDay,
            onSelectDay, onLoad, onLoadWithError, onCancel, modifier
        )
    }
}

@Composable
private fun PrayerList(
    prayers: List<Prayer>,
    isLoading: Boolean,
    errorMessage: String?,
    reminder: String?,
    qiblaDirection: Double?,
    days: List<DayLabel>,
    selectedDay: Int,
    onSelectDay: (Int) -> Unit,
    onLoad: () -> Unit,
    onLoadWithError: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    val day = days.getOrNull(selectedDay)
    val title = when {
        selectedDay == 0 -> "Today's prayer times"
        day != null -> "Prayer times · ${day.weekday} ${day.date}"
        else -> "Prayer times"
    }

    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            DateStrip(days, selectedDay, onSelectDay, Modifier.padding(bottom = 8.dp))
        }
        item {
            HeroCard(day, Modifier.padding(horizontal = 16.dp))
        }
        item {
            PrayerTimesSection(
                prayers = prayers,
                isLoading = isLoading,
                errorMessage = errorMessage,
                reminder = reminder,
                onLoad = onLoad,
                onLoadWithError = onLoadWithError,
                onCancel = onCancel,
                title = title,
                qiblaDirection = qiblaDirection,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }
    }
}

@Composable
private fun HeroCard(day: DayLabel?, modifier: Modifier = Modifier) {
    val appName = stringResource(R.string.app_name)
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
        )
    ) {
        Box(Modifier.padding(16.dp)) {
            Text(
                text = if (day != null) "$appName · ${day.weekday} ${day.date}" else appName,
                style = MaterialTheme.typography.headlineMedium
            )
        }
    }
}

@Composable
fun PrayerCard(prayer: Prayer, modifier: Modifier = Modifier) {
    Card(
        modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) {
                contentDescription = "${prayer.name}, ${prayer.time}"
            }
    ) {
        Row(
            Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(prayer.name, style = MaterialTheme.typography.titleMedium)
            Text(prayer.time, style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Composable
private fun QiblaPlaceholder(modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
        )
    ) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Qibla (coming soon)", style = MaterialTheme.typography.titleMedium)
        }
    }
}

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    ShalatkuTheme {
        HomeScreen(
            prayers = samplePrayers, isLoading = false, errorMessage = null, reminder = null,
            selectedDay = 2, onSelectDay = {}, onLoad = {}, onLoadWithError = {}, onCancel = {}
        )
    }
}

@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
fun HomeScreenDarkPreview() {
    ShalatkuTheme {
        HomeScreen(
            prayers = samplePrayers, isLoading = true, errorMessage = null, reminder = null,
            selectedDay = 2, onSelectDay = {}, onLoad = {}, onLoadWithError = {}, onCancel = {}
        )
    }
}

@Preview(showBackground = true, widthDp = 900, heightDp = 600)
@Composable
fun HomeScreenExpandedPreview() {
    ShalatkuTheme {
        HomeScreen(
            prayers = samplePrayers, isLoading = false, errorMessage = "No connection", reminder = null,
            selectedDay = 2, onSelectDay = {}, onLoad = {}, onLoadWithError = {}, onCancel = {},
            expanded = true
        )
    }
}