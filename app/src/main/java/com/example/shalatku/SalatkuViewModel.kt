package com.example.shalatku

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.shalatku.data.PrayerLogDao
import com.example.shalatku.data.PrayerLogEntry
import com.example.shalatku.data.PrayerRepository
import com.example.shalatku.data.SalatKuSettings
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.IOException
import java.time.LocalDate

class SalatKuViewModel(
    private val dao: PrayerLogDao,
    private val settings: SalatKuSettings,
    private val repository: PrayerRepository = PrayerRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(SalatKuUiState())
    val uiState: StateFlow<SalatKuUiState> = _uiState.asStateFlow()

    // Not UI state: no screen reads it.
    private var loadJob: Job? = null

    private val today: String get() = LocalDate.now().toString()

    init {
        // Room adalah satu-satunya sumber donePrayers.
        viewModelScope.launch {
            dao.observeByDate(today).collect { entries ->
                val done = entries.filter { it.isDone }.map { it.prayerName }
                _uiState.update { it.copy(donePrayers = done) }
            }
        }
        // DataStore adalah satu-satunya sumber roundSize saat aplikasi dibuka.
        viewModelScope.launch {
            settings.roundSize.collect { size ->
                _uiState.update { it.copy(roundSize = size) }
            }
        }
    }

    fun onEvent(event: SalatKuEvent) {
        when (event) {
            is SalatKuEvent.PrayerToggled -> togglePrayer(event.name)
            SalatKuEvent.PrayersCleared -> clearPrayers()
            is SalatKuEvent.DaySelected -> selectDay(event.index)
            SalatKuEvent.TasbihIncremented -> incrementTasbih()
            SalatKuEvent.TasbihReset -> resetTasbih()
            is SalatKuEvent.RoundSizeSelected -> setRoundSize(event.size)
            SalatKuEvent.PrayersLoadRequested -> loadPrayers()
            SalatKuEvent.PrayersLoadRequestedWithFailure -> loadPrayers(shouldFail = true)
            SalatKuEvent.PrayersLoadCancelled -> cancelLoading()
        }
    }

    private fun togglePrayer(name: String) {
        val isDone = name in _uiState.value.donePrayers
        viewModelScope.launch {
            dao.upsert(PrayerLogEntry(prayerName = name, date = today, isDone = !isDone))
        }
    }

    private fun clearPrayers() {
        viewModelScope.launch { dao.clearDate(today) }
    }

    private fun selectDay(index: Int) {
        _uiState.update { it.copy(selectedDay = index) }
    }

    private fun incrementTasbih() {
        _uiState.update { state ->
            val next = state.tasbihCount + 1
            if (next == state.roundSize) {
                state.copy(tasbihCount = 0, completedRounds = state.completedRounds + 1)
            } else {
                state.copy(tasbihCount = next)
            }
        }
    }

    private fun resetTasbih() {
        _uiState.update { it.copy(tasbihCount = 0, completedRounds = 0) }
    }

    private fun setRoundSize(size: Int) {
        // HW12 rule: a new target resets the current count but keeps the completed rounds.
        _uiState.update { it.copy(roundSize = size, tasbihCount = 0) }
        viewModelScope.launch { settings.setRoundSize(size) }
    }

    private fun loadPrayers(shouldFail: Boolean = false) {
        loadJob?.cancel() // a new load replaces any load still in flight
        loadJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                coroutineScope {
                    // ketiga panggilan berjalan bersamaan
                    val prayersDeferred = async {
                        if (shouldFail) repository.getPrayersWithFailure() else repository.getPrayers()
                    }
                    val reminderDeferred = async { repository.getReminder() }
                    val qiblaDeferred = async { repository.getQiblaDirection() }
                    val prayers = prayersDeferred.await()
                    val reminder = reminderDeferred.await()
                    val qibla = qiblaDeferred.await()
                    _uiState.update {
                        it.copy(
                            prayers = prayers,
                            reminder = reminder,
                            qiblaDirection = qibla,
                            isLoading = false
                        )
                    }
                }
            } catch (e: IOException) {
                // only the expected error: CancellationException must keep propagating
                _uiState.update { it.copy(isLoading = false, errorMessage = e.message) }
            }
        }
    }

    private fun cancelLoading() {
        loadJob?.cancel()
        _uiState.update { it.copy(isLoading = false) }
    }
}