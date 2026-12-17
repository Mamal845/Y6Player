package com.example.myplayer.ui.viewmodel

import android.content.ComponentName
import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.example.myplayer.data.model.SongItem
import com.example.myplayer.data.remote.MusicRepository
import com.example.myplayer.playback.PlaybackService
import com.google.common.util.concurrent.MoreExecutors
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PlayerUiState(
    val query: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val songs: List<SongItem> = emptyList(),
    val currentSong: SongItem? = null,
    val isPlaying: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L
)

class PlayerViewModel : ViewModel() {

    private val repository = MusicRepository()
    private var controller: MediaController? = null
    private var searchJob: Job? = null
    private var progressJob: Job? = null

    private val _uiState = MutableStateFlow(
        PlayerUiState(songs = repository.demoTracks())
    )
    val uiState: StateFlow<PlayerUiState> = _uiState.asStateFlow()

    fun connect(context: Context) {
        if (controller != null) return
        val appContext = context.applicationContext
        val token = SessionToken(
            appContext,
            ComponentName(appContext, PlaybackService::class.java)
        )
        val future = MediaController.Builder(appContext, token).buildAsync()
        future.addListener({
            val mediaController = future.get()
            controller = mediaController
            mediaController.addListener(object : Player.Listener {
                override fun onIsPlayingChanged(isPlaying: Boolean) {
                    _uiState.update { it.copy(isPlaying = isPlaying) }
                    if (isPlaying) startProgressLoop() else progressJob?.cancel()
                }

                override fun onPlaybackStateChanged(playbackState: Int) {
                    _uiState.update {
                        it.copy(durationMs = mediaController.duration.coerceAtLeast(0L))
                    }
                }
            })
        }, MoreExecutors.directExecutor())
    }

    fun onQueryChange(newQuery: String) {
        _uiState.update { it.copy(query = newQuery, errorMessage = null) }
        searchJob?.cancel()
        if (newQuery.isBlank()) {
            _uiState.update { it.copy(songs = repository.demoTracks(), isLoading = false) }
            return
        }
        // Debounce 300ms ala Metrolist
        searchJob = viewModelScope.launch {
            delay(300)
            _uiState.update { it.copy(isLoading = true) }
            repository.searchSongs(newQuery)
                .onSuccess { results ->
                    _uiState.update { it.copy(songs = results, isLoading = false) }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = err.message ?: "Gagal mengambil hasil pencarian"
                        )
                    }
                }
        }
    }

    fun playSong(song: SongItem) {
        val url = song.streamUrl
        if (url.isNullOrBlank()) {
            _uiState.update {
                it.copy(
                    currentSong = song,
                    errorMessage = "Lagu ini belum memiliki URL audio. Hubungkan stream resolver milikmu di MusicRepository."
                )
            }
            return
        }

        val metadata = MediaMetadata.Builder()
            .setTitle(song.title)
            .setArtist(song.artist)
            .setArtworkUri(song.thumbnailUrl?.let { Uri.parse(it) })
            .build()

        val item = MediaItem.Builder()
            .setMediaId(song.id)
            .setUri(url)
            .setMediaMetadata(metadata)
            .build()

        controller?.apply {
            setMediaItem(item)
            prepare()
            play()
        }

        _uiState.update { it.copy(currentSong = song, errorMessage = null) }
    }

    fun togglePlayPause() {
        controller?.let {
            if (it.isPlaying) it.pause() else it.play()
        }
    }

    fun seekTo(positionMs: Long) {
        controller?.seekTo(positionMs)
        _uiState.update { it.copy(positionMs = positionMs) }
    }

    private fun startProgressLoop() {
        progressJob?.cancel()
        progressJob = viewModelScope.launch {
            while (true) {
                val c = controller ?: break
                _uiState.update {
                    it.copy(
                        positionMs = c.currentPosition.coerceAtLeast(0L),
                        durationMs = c.duration.coerceAtLeast(0L)
                    )
                }
                delay(500)
            }
        }
    }

    override fun onCleared() {
        progressJob?.cancel()
        searchJob?.cancel()
        controller?.release()
        controller = null
        repository.close()
        super.onCleared()
    }
}
