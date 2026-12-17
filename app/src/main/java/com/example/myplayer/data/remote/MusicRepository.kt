package com.example.myplayer.data.remote

import com.example.myplayer.data.model.SongItem
import com.metrolist.innertubex.InnerTube
import com.metrolist.innertubex.models.SearchFilter
import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Lapisan repositori untuk mengambil metadata pencarian lagu dari InnerTubeX.
 *
 * Catatan: InnerTubeX menggunakan versi 0.x eksperimental. Sesuaikan pemetaan
 * field respons bila kamu memperbarui versi dependensi di Gradle.
 */
class MusicRepository {

    private val httpClient = HttpClient(OkHttp)
    private val client = InnerTube(httpClient = httpClient)

    suspend fun searchSongs(query: String): Result<List<SongItem>> = withContext(Dispatchers.IO) {
        if (query.isBlank()) return@withContext Result.success(emptyList())
        runCatching {
            val page = client.searchPage(query = query, filter = SearchFilter.SONGS)
            page.items.mapIndexed { index, item ->
                SongItem(
                    id = item.id ?: "item_$index",
                    title = item.title,
                    artist = item.subtitle ?: "Unknown Artist",
                    thumbnailUrl = item.thumbnail
                )
            }
        }
    }

    /**
     * Contoh daftar audio publik/lokal untuk pengujian cepat pemutar Media3
     * saat belum menghubungkan sumber streaming milikmu sendiri.
     */
    fun demoTracks(): List<SongItem> = listOf(
        SongItem(
            id = "demo_1",
            title = "SoundHelix Song 1",
            artist = "Demo Audio",
            durationText = "6:12",
            streamUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-1.mp3"
        ),
        SongItem(
            id = "demo_2",
            title = "SoundHelix Song 2",
            artist = "Demo Audio",
            durationText = "7:05",
            streamUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-2.mp3"
        ),
        SongItem(
            id = "demo_3",
            title = "SoundHelix Song 3",
            artist = "Demo Audio",
            durationText = "5:44",
            streamUrl = "https://www.soundhelix.com/examples/mp3/SoundHelix-Song-3.mp3"
        )
    )

    fun close() {
        client.close()
        httpClient.close()
    }
}
