package com.brecords.app

import android.net.Uri

data class MusicTrack(
    val id: Long,
    val title: String,
    val artist: String,
    val album: String,
    val durationMs: Long,
    val uri: Uri
) {
    val durationLabel: String
        get() {
            val totalSeconds = durationMs / 1000
            return "%d:%02d".format(totalSeconds / 60, totalSeconds % 60)
        }
}
