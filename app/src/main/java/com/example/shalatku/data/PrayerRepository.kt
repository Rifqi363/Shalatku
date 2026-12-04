package com.example.shalatku.data

import com.example.shalatku.Prayer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import retrofit2.HttpException
import java.io.IOException
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

// Koordinat tetap (contoh: Yogyakarta). Ganti dengan kotamu dan catat di hasil ujimu.
private const val LATITUDE = -7.7956
private const val LONGITUDE = 110.3695

class PrayerRepository {

    // Tahap 4: jadwal salat nyata dari AlAdhan.
    suspend fun getPrayers(): List<Prayer> =
        withContext(Dispatchers.IO) {
            try {
                val date = LocalDate.now()
                    .format(DateTimeFormatter.ofPattern("dd-MM-yyyy", Locale.US))
                val t = AladhanClient.api.getTimings(date, LATITUDE, LONGITUDE).data.timings
                listOf(
                    Prayer("Subuh", t["Fajr"]?.take(5) ?: "--:--"),
                    Prayer("Dzuhur", t["Dhuhr"]?.take(5) ?: "--:--"),
                    Prayer("Ashar", t["Asr"]?.take(5) ?: "--:--"),
                    Prayer("Maghrib", t["Maghrib"]?.take(5) ?: "--:--"),
                    Prayer("Isya", t["Isha"]?.take(5) ?: "--:--"),
                )
            } catch (e: HttpException) {
                // HttpException bukan IOException; tanpa ini aplikasi crash saat server error.
                throw IOException("Server error ${e.code()}")
            }
        }

    // Tombol "Load (fail)": kegagalan simulasi, tetap dipertahankan.
    suspend fun getPrayersWithFailure(): List<Prayer> =
        withContext(Dispatchers.IO) {
            delay(1000L)
            throw IOException("No connection")
        }

    // Tahap 1: pengingat dari server sungguhan.
    suspend fun getReminder(): String =
        withContext(Dispatchers.IO) {
            try {
                RetrofitClient.api.getReminder(1).title
            } catch (e: HttpException) {
                throw IOException("Server error ${e.code()}")
            }
        }

    // Tahap 5: arah kiblat.
    suspend fun getQiblaDirection(): Double =
        withContext(Dispatchers.IO) {
            try {
                AladhanClient.api.getQibla(LATITUDE, LONGITUDE).data.direction
            } catch (e: HttpException) {
                throw IOException("Server error ${e.code()}")
            }
        }
}