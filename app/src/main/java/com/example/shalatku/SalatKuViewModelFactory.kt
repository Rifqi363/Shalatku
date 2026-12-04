package com.example.shalatku

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.shalatku.data.DatabaseProvider
import com.example.shalatku.data.SalatKuSettingsRepository

class SalatKuViewModelFactory(private val context: Context) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T =
        SalatKuViewModel(
            dao = DatabaseProvider.getDatabase(context).prayerLogDao(),
            settings = SalatKuSettingsRepository(context)
        ) as T
}