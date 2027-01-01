package com.example.audio

/**
 * Tracks whether any in-app video player (Prophets Stories or Education) is actively playing,
 * so background Salawat voice reminders can avoid interrupting active video playback.
 */
object VideoPlaybackTracker {
    @Volatile
    var isPlaying: Boolean = false
}
