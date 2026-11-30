package com.example.ui.utils

import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.core.content.FileProvider
import com.example.domain.model.Song
import com.example.domain.model.Video
import java.io.File

fun shareFile(context: Context, filePath: String, mimeType: String = "*/*") {
    try {
        val uri: Uri = if (filePath.startsWith("content://")) {
            Uri.parse(filePath)
        } else {
            val file = File(filePath)
            if (!file.exists()) {
                Toast.makeText(context, "File not found", Toast.LENGTH_SHORT).show()
                return
            }
            FileProvider.getUriForFile(
                context,
                "${context.packageName}.provider",
                file
            )
        }
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(intent, "Share File")
        chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(chooser)
    } catch (e: Exception) {
        try {
            val simpleIntent = Intent(Intent.ACTION_SEND).apply {
                type = mimeType
                putExtra(Intent.EXTRA_STREAM, Uri.parse(filePath))
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooser = Intent.createChooser(simpleIntent, "Share File")
            chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(chooser)
        } catch (ex: Exception) {
            Toast.makeText(context, "Could not share file", Toast.LENGTH_SHORT).show()
        }
    }
}

fun shareVideos(context: Context, videos: List<Video>) {
    if (videos.isEmpty()) return
    if (videos.size == 1) {
        val v = videos.first()
        shareFile(context, v.path.ifBlank { v.uri }, "video/*")
        return
    }
    try {
        val uris = ArrayList<Uri>()
        for (video in videos) {
            val uri: Uri? = when {
                video.path.isNotBlank() && !video.path.startsWith("content://") && !video.path.startsWith("http") -> {
                    val file = File(video.path)
                    if (file.exists()) {
                        FileProvider.getUriForFile(context, "${context.packageName}.provider", file)
                    } else if (video.uri.startsWith("content://")) {
                        Uri.parse(video.uri)
                    } else null
                }
                video.uri.startsWith("content://") -> Uri.parse(video.uri)
                else -> null
            }
            if (uri != null) {
                uris.add(uri)
            }
        }

        if (uris.isEmpty()) {
            val links = videos.mapNotNull { it.uri.takeIf { u -> u.isNotBlank() } }
            if (links.isEmpty()) {
                Toast.makeText(context, "No shareable video files found", Toast.LENGTH_SHORT).show()
                return
            }
            val textIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, links.joinToString("\n"))
            }
            val chooser = Intent.createChooser(textIntent, "Share Videos")
            chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(chooser)
            return
        }

        val intent = Intent(Intent.ACTION_SEND_MULTIPLE).apply {
            type = "video/*"
            putParcelableArrayListExtra(Intent.EXTRA_STREAM, uris)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            val clipData = ClipData.newRawUri("Videos", uris.first())
            for (i in 1 until uris.size) {
                clipData.addItem(ClipData.Item(uris[i]))
            }
            this.clipData = clipData
        }
        val chooser = Intent.createChooser(intent, "Share ${uris.size} Videos")
        chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(chooser)
    } catch (e: Exception) {
        Toast.makeText(context, "Could not share selected videos", Toast.LENGTH_SHORT).show()
    }
}

fun shareSongs(context: Context, songs: List<Song>) {
    if (songs.isEmpty()) return
    if (songs.size == 1) {
        val s = songs.first()
        shareFile(context, s.dataPath.ifBlank { s.uri }, "audio/*")
        return
    }
    try {
        val uris = ArrayList<Uri>()
        for (song in songs) {
            val uri: Uri? = when {
                song.dataPath.isNotBlank() && !song.dataPath.startsWith("content://") && !song.dataPath.startsWith("http") -> {
                    val file = File(song.dataPath)
                    if (file.exists()) {
                        FileProvider.getUriForFile(context, "${context.packageName}.provider", file)
                    } else if (song.uri.startsWith("content://")) {
                        Uri.parse(song.uri)
                    } else null
                }
                song.uri.startsWith("content://") -> Uri.parse(song.uri)
                else -> null
            }
            if (uri != null) {
                uris.add(uri)
            }
        }

        if (uris.isEmpty()) {
            Toast.makeText(context, "No shareable audio files found", Toast.LENGTH_SHORT).show()
            return
        }

        val intent = Intent(Intent.ACTION_SEND_MULTIPLE).apply {
            type = "audio/*"
            putParcelableArrayListExtra(Intent.EXTRA_STREAM, uris)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            val clipData = ClipData.newRawUri("Audio", uris.first())
            for (i in 1 until uris.size) {
                clipData.addItem(ClipData.Item(uris[i]))
            }
            this.clipData = clipData
        }
        val chooser = Intent.createChooser(intent, "Share ${uris.size} Songs")
        chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(chooser)
    } catch (e: Exception) {
        Toast.makeText(context, "Could not share selected songs", Toast.LENGTH_SHORT).show()
    }
}
