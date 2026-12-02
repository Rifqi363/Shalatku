package com.example.shalatku

sealed interface SalatKuEvent {
    data class PrayerToggled(val name: String) : SalatKuEvent
    data object PrayersCleared : SalatKuEvent
    data class DaySelected(val index: Int) : SalatKuEvent
    data object TasbihIncremented : SalatKuEvent
    data object TasbihReset : SalatKuEvent
    data class RoundSizeSelected(val size: Int) : SalatKuEvent

    // HW13: Refresh and Retry in the prayer-times section both send this.
    data object PrayerTimesRefreshed : SalatKuEvent
}
