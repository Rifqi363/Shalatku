package com.example.shalatku

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.shalatku.ui.theme.ShalatkuTheme

// Stateless. The checkbox toggles done/undone; the prayer name opens the detail screen (M17).
@Composable
fun TrackerScreen(
    prayers: List<Prayer>,
    donePrayers: List<String>,
    doneCount: Int,
    onToggle: (String) -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier,
    onPrayerClick: (String) -> Unit = {}
) {
    LazyColumn(modifier = modifier, contentPadding = PaddingValues(16.dp)) {
        item {
            Text("Prayer Tracker", style = MaterialTheme.typography.headlineMedium)
            Text(
                "$doneCount of ${prayers.size} prayers done today",
                style = MaterialTheme.typography.bodyLarge
            )
            // HW12 Part A: the screen only reports the tap. The ViewModel clears the list.
            OutlinedButton(onClick = onClear) { Text("Clear all") }
            Spacer(Modifier.height(16.dp))
        }
        items(prayers, key = { it.name }) { prayer ->
            val done = prayer.name in donePrayers
            // M11: 48dp row. The checkbox and the name are two separate TalkBack targets, so each one
            // keeps its own action (toggle vs open details). Merging the whole row into one node
            // would leave TalkBack users with only one of the two.
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = done,
                    onCheckedChange = { onToggle(prayer.name) },
                    modifier = Modifier.semantics {
                        contentDescription = prayer.name
                        stateDescription = if (done) "Done" else "Not done"
                    }
                )
                Text(
                    prayer.name,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .clickable(onClickLabel = "Open details for ${prayer.name}") {
                            onPrayerClick(prayer.name)
                        }
                        .wrapContentHeight(Alignment.CenterVertically)
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun TrackerScreenPreview() {
    ShalatkuTheme {
        TrackerScreen(
            prayers = samplePrayers,
            donePrayers = listOf("Subuh", "Dzuhur"),
            doneCount = 2,
            onToggle = {},
            onClear = {}
        )
    }
}
