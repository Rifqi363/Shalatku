# SalatKu

SIF502 Pengembangan Aplikasi Bergerak, Ganjil 2026/2027. Package `com.example.shalatku`.

Aplikasi Jetpack Compose dengan arsitektur MVVM: satu `ViewModel` berbasis `StateFlow`, state hoisting, tema Material 3 (hijau dan pasir), dukungan aksesibilitas, dan tata letak adaptif dua panel. Proyek ini adalah baseline template kuliah ditambah pekerjaan sendiri: **HW13** (jadwal salat dengan state Loading/Success/Error) dan **Meeting 17** (Navigation Compose di tab Tracker).

## Menjalankan

1. Buka folder ini di Android Studio (**File > Open**). `local.properties` dibuat otomatis dan tidak ikut di-commit.
2. Pasang **Android SDK Platform 37** (`compileSdk = 37`) jika diminta, lalu tunggu Gradle sync (wrapper mengunduh Gradle 9.6.0, pakai JDK 17 ke atas).
3. Jalankan di emulator atau perangkat (**minSdk 26**).

Command line (butuh `ANDROID_HOME` atau `local.properties` berisi `sdk.dir=...`):

```bash
./gradlew assembleDebug testDebugUnitTest
```

## Versi

| Item | Versi |
|---|---|
| Android Gradle Plugin | 9.5.3 |
| Kotlin | 2.2.10 |
| Compose BOM | 2026.02.01 |
| Gradle wrapper | 9.6.0 |
| Navigation Compose / kotlinx-serialization-json | 2.10.2 / 1.9.0 |
| `lifecycle-runtime-ktx`, `lifecycle-viewmodel-compose`, `lifecycle-runtime-compose` | 2.11.0, semuanya lewat `version.ref = "lifecycleRuntimeKtx"` |
| compileSdk / targetSdk / minSdk | 37 / 37 / 26 |

## Fitur

| Fitur | Isi | File |
|---|---|---|
| Compose Basics, Static Home Layout | `Scaffold`, hero card, `PrayerCard` | `HomeScreen.kt`, `MainActivity.kt` |
| State Hoisting | Layar stateless, event naik, state turun | `TasbihScreen.kt`, `TrackerScreen.kt`, `MainActivity.kt` |
| Lists, Grids & Theming | `LazyColumn`, `LazyRow` (strip tanggal), `LazyVerticalGrid` (Log), tema hijau dan pasir | `HomeScreen.kt`, `DateStrip.kt`, `LogScreen.kt`, `ui/theme/*` |
| Accessibility & Adaptive Layout | Semantics, target 48dp, preview font besar / gelap / expanded, dua panel di lebar >= 840dp | semua layar, `EXPANDED_WIDTH_DP` di `MainActivity.kt` |
| MVVM, UI State, StateFlow | `SalatKuViewModel`, `SalatKuUiState`, `collectAsStateWithLifecycle()` | `SalatKuViewModel.kt`, `SalatKuUiState.kt` |
| Derived State | `doneCount` dihitung di kelas state | `SalatKuUiState.kt` |
| Single Event Entry Point | `SalatKuEvent` dan satu `onEvent()` publik | `SalatKuEvent.kt`, `SalatKuViewModel.kt` |
| Clear All + Round Size | `PrayersCleared`, `RoundSizeSelected` (33 / 99 / 100) | `TrackerScreen.kt`, `TasbihScreen.kt` |
| **HW13** Jadwal salat | `PrayerTimesUiState` (Loading/Success/Error), `PrayerTimesSection`, tombol Refresh/Retry. Panggilan ganjil sukses, genap gagal | `PrayerTimesUiState.kt`, `PrayerTimesSection.kt`, `SalatKuViewModel.kt` |
| **M17** Navigation | `NavHost` kecil di tab Tracker: rute type-safe `Home` dan `PrayerDetail(name)` | `navigation/Destinations.kt`, `ui/screens/PrayerDetailScreen.kt`, `MainActivity.kt` (`TrackerTabWithDetail`) |

## Layar dan signature

| Layar | Signature |
|---|---|
| Home | `HomeScreen(selectedDay, onSelectDay, prayerTimes, onRefreshPrayerTimes, modifier, days = sampleDays, expanded = false)` |
| Tracker | `TrackerScreen(prayers, donePrayers, doneCount, onToggle, onClear, modifier, onPrayerClick = {})` |
| Tasbih | `TasbihScreen(count, rounds, roundSize, onIncrement, onReset, onSelectRoundSize, modifier)` |
| Log | `LogScreen(cells, modifier)` |
| Detail | `PrayerDetailScreen(prayer, onBack, modifier)` |
| Tab Tracker (NavHost) | `TrackerTabWithDetail(viewModel, uiState, modifier)` |

`SalatKuViewModel` hanya membuka `uiState: StateFlow<SalatKuUiState>` dan `onEvent(event: SalatKuEvent)`. Semua fungsi aksi bersifat `private`. `ShalatkuApp(viewModel = viewModel())` membuat ViewModel dan meneruskannya ke `TrackerTabWithDetail` (sesuai Task D); tab yang aktif disimpan di sana dengan `rememberSaveable`, bukan di `SalatKuUiState`.

## Perbedaan dari template, dan alasannya

1. **Home memakai `prayerTimes`, bukan `prayers`.** Daftar salat di Home sekarang datang dari state HW13 (`PrayerTimesSection` memakai `PrayerCard`). Sebelumnya daftar yang sama tampil dua kali.
2. **Strip tanggal memakai kalender sungguhan.** `upcomingDays()` menghasilkan hari ini sampai enam hari ke depan (nama hari mengikuti bahasa perangkat), jadi indeks 0 selalu hari ini, cocok dengan `selectedDay = 0`. `sampleDays` tetap ada untuk preview dan data contoh Log.
3. **Tema dilengkapi.** Template hanya mengisi enam warna, sisanya jatuh ke baseline ungu (teks pada chip hijau, kartu salat, navigation bar, outline). `Color.kt` dan `Theme.kt` kini mengisi seluruh peran warna yang dipakai app.
4. **Tracker: dua target aksesibilitas.** Checkbox mengubah selesai/belum (dibaca "Done"/"Not done"), nama salat membuka detail (M17). Keduanya tidak digabung menjadi satu node agar pengguna TalkBack tetap bisa memakai keduanya.
5. **Tasbih bisa di-scroll** (`verticalScroll`) supaya tombol tetap terjangkau di landscape dan font besar.
6. **Sel Log** punya label "Subuh, Mon: Done" dan diwarnai (selesai = hijau), tidak hanya simbol.
7. **Nama aplikasi** dari `R.string.app_name` ("SalatKu"), bukan teks "Shalatku" yang ditulis langsung di hero card.
8. **File `SalatKuViewModel.kt`** namanya disamakan dengan kelasnya (sebelumnya `SalatkuViewModel.kt`).
9. **Dependensi** `lifecycle-viewmodel-compose` dan `material-icons-core` dipindah ke version catalog. Sebelumnya `viewmodel-compose` dikunci 2.8.7 sementara lifecycle lain 2.11.0.
10. **Aturan R8** ada di `app/src/main/keepRules/rules.keep`. AGP 9 menggabungkan semua file di folder itu otomatis, jadi `proguard-rules.pro` ala template tidak dipakai.
11. **Data salat** kembali ke lima salat wajib (Subuh, Dzuhur, Ashar, Maghrib, Isya), sesuai Log "7 hari, 5 salat".

## Batasan

- ViewModel selamat dari rotasi, bukan dari process death.
- Log masih data contoh (`sampleLog`); belum ada pencatatan per hari.
- Jadwal salat HW13 adalah simulasi (delay 1,5 detik, gagal di panggilan genap), bukan jaringan sungguhan.
- Stack navigasi tab Tracker hilang saat pindah tab (NavHost berada di dalam cabang `when`); itu bagian Meeting 18.

Lihat `NOTES.md` untuk catatan dosen tentang dua jebakan StateFlow.
