# MyMusicPlayer (Kotlin + Jetpack Compose + Media3 + InnerTubeX)

Starter template proyek Android *music player* bergaya Material 3 gelap dengan:
- **Jetpack Compose + Material 3** (`HomeScreen`, `MiniPlayer`, *dynamic color*)
- **AndroidX Media3 (ExoPlayer + MediaSessionService)** untuk pemutaran latar belakang & notifikasi
- **InnerTubeX** (via JitPack) untuk pencarian metadata lagu dengan *debounce* 300 ms
- **GitHub Actions workflow** (`.github/workflows/build-apk.yml`) untuk auto-build file APK di cloud

## Cara Build APK Otomatis lewat GitHub Actions

1. Ekstrak file ZIP ini.
2. Buat repositori baru di GitHub, lalu *push* seluruh isi folder `MyMusicPlayer` (pastikan folder `.github/workflows/` ikut ter-upload).
3. Buka tab **Actions** di repositori GitHub kamu → pilih workflow **Build Android APK** → klik **Run workflow** (atau otomatis jalan saat *push* ke branch `main`).
4. Setelah selesai (centang hijau), unduh file `MyMusicPlayer-debug-apk` di bagian **Artifacts**, ekstrak, lalu pasang `app-debug.apk` di HP Android.

## Catatan Penting

- `InnerTubeX` masih versi `0.x` eksperimental, sehingga nama properti respons (seperti `page.items`, `item.title`, `item.subtitle`, `item.thumbnail`) mungkin perlu disesuaikan saat kamu meng-upgrade versi library.
- Saat belum menghubungkan sumber URL *stream* audio milikmu, aplikasi menampilkan 3 lagu demo publik (`SoundHelix`) agar pemutaran **ExoPlayer + MediaSessionService** tetap bisa langsung diuji.
- Tidak perlu menyertakan file `gradlew` karena GitHub Actions memakai `gradle/actions/setup-gradle@v4` dengan Gradle 8.10.2.
