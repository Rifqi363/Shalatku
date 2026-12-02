package com.example.shalatku.navigation

import kotlinx.serialization.Serializable

// Rute type-safe untuk NavHost kecil di dalam tab Tracker (Meeting 17).

@Serializable
object Home

@Serializable
data class PrayerDetail(val name: String)