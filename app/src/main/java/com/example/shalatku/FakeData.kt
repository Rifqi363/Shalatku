package com.example.shalatku

import com.example.shalatku.data.PrayerLogDao
import com.example.shalatku.data.PrayerLogEntry
import com.example.shalatku.data.SalatKuSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update

class FakePrayerLogDao : PrayerLogDao {
    private val rows = MutableStateFlow<List<PrayerLogEntry>>(emptyList())

    override suspend fun upsert(entry: PrayerLogEntry) {
        rows.update { list ->
            list.filterNot { it.prayerName == entry.prayerName && it.date == entry.date } + entry
        }
    }

    override fun observeByDate(date: String): Flow<List<PrayerLogEntry>> =
        rows.map { list -> list.filter { it.date == date } }

    override suspend fun clearDate(date: String) {
        rows.update { list -> list.filterNot { it.date == date } }
    }
}

class FakeSettings(initial: Int = 33) : SalatKuSettings {
    private val size = MutableStateFlow(initial)
    override val roundSize: Flow<Int> = size
    override suspend fun setRoundSize(size: Int) {
        this.size.value = size
    }
}