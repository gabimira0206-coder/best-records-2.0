package com.brecords.app

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import java.io.File

object PlaylistExporter {
    fun shareM3u(context: Context, tracks: List<MusicTrack>) {
        val file = File(context.cacheDir, "best_records_playlist.m3u")
        file.bufferedWriter().use { writer ->
            writer.appendLine("#EXTM3U")
            tracks.forEach { track ->
                writer.appendLine("#EXTINF:${track.durationMs / 1000},${track.artist} - ${track.title}")
                writer.appendLine(track.uri.toString())
            }
        }
        // Share as text for this first prototype. A later version will use Storage Access Framework
        // to save a portable M3U with paths that Lark Player can resolve.
        val text = file.readText()
        val send = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, "BEST RECORDS playlist")
            putExtra(Intent.EXTRA_TEXT, text)
        }
        context.startActivity(Intent.createChooser(send, "Compartir playlist"))
    }
}
