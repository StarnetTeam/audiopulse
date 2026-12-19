package com.audiopulse.play.play

import android.util.Log
import com.tec.tvservice.TVDeviceImpl

/**
 * Compatibility boundary for the Play vendor player.
 * The supplied DTVPlayer registers native methods on com.tec.tvservice.TVDeviceImpl.
 * On non-Play devices every call safely returns false.
 */
class PlayDvbBridge {
    private var nativeReady = false

    init {
        nativeReady = TVDeviceImpl.ensureLoaded()
    }

    fun statusText(): String = if (nativeReady) {
        "Play DVB • الربط الأصلي متاح"
    } else {
        "Play DVB • وضع التوافق (مكتبات الجهاز غير متاحة)"
    }

    fun setOfficialAudio(index: Int): Boolean = nativeReady && runCatching {
        TVDeviceImpl.switchDtvAudio(index)
        true
    }.getOrElse { log(it); false }

    /** IP Audio is owned by the vendor middleware; this stores/validates the config boundary. */
    fun setIpAudio(url: String): Boolean = url.startsWith("http://") || url.startsWith("https://")

    fun setIpAudioDelayMs(delayMs: Int): Boolean = delayMs in -120_000..120_000

    fun setVideoDelayMs(delayMs: Int): Boolean = nativeReady && runCatching {
        TVDeviceImpl.videoDelayMs(delayMs.coerceIn(-120_000, 120_000))
        true
    }.getOrElse { log(it); false }

    fun closeVideoDelay(): Boolean = nativeReady && runCatching {
        TVDeviceImpl.videoDelayClose()
        true
    }.getOrElse { log(it); false }

    private fun log(t: Throwable) = Log.w("AudioPulsePlay", "Play native call unavailable", t)
}
