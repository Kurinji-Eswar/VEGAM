package com.vegam.pilot
import android.content.Context
import android.media.MediaPlayer
import com.vegam.core.*
/** Bundled-only audio mapping. Missing reviewed recordings are explicitly silent; no TTS/network fallback. */
class PilotAudio(private val context:Context):LocalAudio{
 private val ids=setOf("school_crossing","junction","check_in","gps_unavailable","monitoring_reduced","simulated_alert")
 override fun play(cueId:String,language:String,done:(AudioResult)->Unit):AudioHandle{if(cueId !in ids||language !in setOf("en","ta")){done(AudioResult.MISSING_RECORDING);return AudioHandle{}};val afd=try{context.assets.openFd("audio/$language/$cueId.ogg")}catch(_:Exception){done(AudioResult.MISSING_RECORDING);return AudioHandle{}};val p=MediaPlayer();var live=true;fun release(){if(live){live=false;p.release()}};return try{p.setDataSource(afd.fileDescriptor,afd.startOffset,afd.length);afd.close();p.setOnCompletionListener{release();done(AudioResult.COMPLETED)};p.setOnErrorListener{_,_,_->release();done(AudioResult.FAILED);true};p.prepareAsync();AudioHandle{release()}}catch(_:Exception){release();done(AudioResult.FAILED);AudioHandle{}}}
}
