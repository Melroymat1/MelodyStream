package com.melodystream.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.media.MediaMetadata
import android.media.session.MediaSession
import android.media.session.PlaybackState
import android.os.Binder
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import com.melodystream.R
import com.melodystream.data.Song

class MusicPlayerService : Service() {
    private lateinit var exoPlayer: ExoPlayer
    private lateinit var mediaSession: MediaSession
    private var currentSong: Song? = null
    private val queue = mutableListOf<Song>()
    private var currentIndex: Int = -1
    
    private val binder = MusicPlayerBinder()
    
    inner class MusicPlayerBinder : Binder() {
        fun getService(): MusicPlayerService = this@MusicPlayerService
    }
    
    override fun onCreate() {
        super.onCreate()
        exoPlayer = ExoPlayer.Builder(this).build()
        mediaSession = MediaSession(this, "MusicPlayerService")
        
        // Set up media session callbacks
        mediaSession.setCallback(object : MediaSession.Callback() {
            override fun onPlay() {
                exoPlayer.play()
                updatePlaybackState()
            }
            
            override fun onPause() {
                exoPlayer.pause()
                updatePlaybackState()
            }
            
            override fun onSkipToNext() {
                playNext()
            }
            
            override fun onSkipToPrevious() {
                playPrevious()
            }
        })
        
        mediaSession.isActive = true
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        startForegroundEmpty()
        return START_STICKY
    }
    
    override fun onBind(intent: Intent?): IBinder {
        return binder
    }
    
    fun playSong(song: Song) {
        currentSong = song
        val mediaItem = MediaItem.fromUri(song.url)
        exoPlayer.setMediaItem(mediaItem)
        exoPlayer.prepare()
        exoPlayer.play()
        updateMediaSessionMetadata(song)
        updatePlaybackState()
        startForegroundNotification(song)
        // Update current index if song exists in queue
        val idx = queue.indexOfFirst { it.id == song.id }
        if (idx >= 0) currentIndex = idx
    }
    
    fun pause() {
        exoPlayer.pause()
        updatePlaybackState()
    }
    
    fun resume() {
        exoPlayer.play()
        updatePlaybackState()
    }
    
    fun isPlaying(): Boolean {
        return exoPlayer.isPlaying
    }
    
    fun getCurrentPosition(): Long {
        return exoPlayer.currentPosition
    }
    
    fun getDuration(): Long {
        return exoPlayer.duration
    }
    
    fun seekTo(position: Long) {
        exoPlayer.seekTo(position)
    }
    
    private fun updateMediaSessionMetadata(song: Song) {
        val metadata = MediaMetadata.Builder()
            .putString(MediaMetadata.METADATA_KEY_TITLE, song.title)
            .putString(MediaMetadata.METADATA_KEY_ARTIST, song.artist)
            .putString(MediaMetadata.METADATA_KEY_ALBUM, song.album)
            .build()
        mediaSession.setMetadata(metadata)
    }
    
    private fun updatePlaybackState() {
        val state = if (exoPlayer.isPlaying) {
            PlaybackState.STATE_PLAYING
        } else {
            PlaybackState.STATE_PAUSED
        }
        
        val playbackState = PlaybackState.Builder()
            .setActions(
                PlaybackState.ACTION_PLAY or
                        PlaybackState.ACTION_PAUSE or
                        PlaybackState.ACTION_SKIP_TO_NEXT or
                        PlaybackState.ACTION_SKIP_TO_PREVIOUS
            )
            .setState(state, exoPlayer.currentPosition, 1.0f)
            .build()
            
        mediaSession.setPlaybackState(playbackState)
    }
    
    private fun startForegroundNotification(song: Song) {
        createNotificationChannel()
        
        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle(song.title)
            .setContentText(song.artist)
            .setSmallIcon(R.drawable.ic_notification)
            .build()
            
        startForeground(1, notification)
    }
    
    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Music Player Channel",
                NotificationManager.IMPORTANCE_LOW
            )
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }
    
    fun playNext() {
        if (currentIndex >= 0 && currentIndex + 1 < queue.size) {
            currentIndex += 1
            playSong(queue[currentIndex])
        }
    }
    
    fun playPrevious() {
        if (currentIndex > 0 && currentIndex < queue.size) {
            currentIndex -= 1
            playSong(queue[currentIndex])
        }
    }
    
    companion object {
        private const val CHANNEL_ID = "MusicPlayerChannel"
    }

    private fun startForegroundEmpty() {
        createNotificationChannel()
        val notification = NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("MelodyStream")
            .setContentText("Playing")
            .setSmallIcon(R.drawable.ic_notification)
            .build()
        startForeground(1, notification)
    }

    fun setQueue(songs: List<Song>, startIndex: Int) {
        queue.clear()
        queue.addAll(songs)
        currentIndex = startIndex.coerceIn(0, songs.lastIndex)
        playSong(queue[currentIndex])
    }

    fun getCurrentSong(): Song? = currentSong
}