package com.vegam.data

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import com.vegam.core.*

/** Local files only. Missing reviewed recordings are explicit; no TTS or network fallback. */
class AssetAudio(private val context: Context) : LocalAudio {
    override fun play(cueId: String, language: String, done: (AudioResult) -> Unit): AudioHandle {
        if (cueId !in setOf("school_crossing","road_conflict","check_in") || language !in setOf("en","ta")) {
            done(AudioResult.MISSING_RECORDING); return AudioHandle {}
        }
        val asset=try { context.assets.openFd("audio/$language/$cueId.ogg") } catch (_: Exception) {
            done(AudioResult.MISSING_RECORDING); return AudioHandle {}
        }
        val player=MediaPlayer()
        var active=true
        fun release() { if (active) { active=false; player.setOnPreparedListener(null); player.setOnCompletionListener(null); player.setOnErrorListener(null); player.release() } }
        try {
            player.setAudioAttributes(AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_ASSISTANCE_NAVIGATION_GUIDANCE).setContentType(AudioAttributes.CONTENT_TYPE_SPEECH).build())
            asset.use { player.setDataSource(it.fileDescriptor,it.startOffset,it.length) }
            player.setOnPreparedListener { if (active) it.start() }
            player.setOnCompletionListener { if (active) { release(); done(AudioResult.COMPLETED) } }
            player.setOnErrorListener { _,_,_ -> if (active) { release(); done(AudioResult.FAILED) }; true }
            player.prepareAsync()
        } catch (_: Exception) { release(); done(AudioResult.FAILED) }
        return AudioHandle { release() }
    }
}
