package com.example.shalatku.data

import androidx.room.Entity

// Kunci gabungan (bukan id otomatis): REPLACE menimpa baris yang sama, tidak menumpuk baris baru.
@Entity(tableName = "prayer_log", primaryKeys = ["prayerName", "date"])
data class PrayerLogEntry(
    val prayerName: String,
    val date: String, // yyyy-MM-dd
    val isDone: Boolean
)