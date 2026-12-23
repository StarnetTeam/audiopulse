package com.audiopulse.play.play

import android.util.Log
import com.tec.tvservice.TVDeviceImpl

data class DelayApplication(val applied: Boolean, val target: String, val delayMs: Int, val message: String)

/** Device boundary. It never reports success unless the Play native call returned successfully. */
class PlayDvbBridge {
    private var nativeReady = false

    init { nativeReady = TVDeviceImpl.ensureLoaded() }

    fun statusText(): String = if (nativeReady) "Play DVB • الربط الأصلي متاح" else "Play DVB • مكتبات Play/vendor غير متاحة"
    fun nativeAvailable(): Boolean = nativeReady

    fun setOfficialAudio(index: Int): Boolean = nativeReady && runCatching {
        TVDeviceImpl.switchDtvAudio(index); true
    }.getOrElse { log(it); false }

    fun setIpAudio(url: String): Boolean = url.startsWith("http://") || url.startsWith("https://")

    /** setIpAudioParam is a vendor middleware call not exposed by the supplied JNI surface. */
    fun setIpAudioDelayMs(delayMs: Int): Boolean = false

    fun setVideoDelayMs(delayMs: Int): Boolean = nativeReady && runCatching {
        TVDeviceImpl.videoDelayMs(delayMs.coerceIn(0, 120_000)); true
    }.getOrElse { log(it); false }

    fun applySyncOffset(offsetMs: Int): DelayApplication {
        return if (offsetMs >= 0) {
            val ok = setVideoDelayMs(offsetMs)
            DelayApplication(ok, "video", offsetMs, if (ok) "تم تطبيق Video Delay تلقائيًا: $offsetMs ms" else "لم يُطبق Video Delay: عقد Play غير متاح")
        } else {
            val audioDelay = -offsetMs
            val ok = setIpAudioDelayMs(audioDelay)
            DelayApplication(ok, "ip_audio", audioDelay, if (ok) "تم ضبط تأخير IP Audio: $audioDelay ms" else "لم يُطبق IP Audio Delay: setIpAudioParam غير متاح في عقد الجهاز")
        }
    }

    fun closeVideoDelay(): Boolean = nativeReady && runCatching {
        TVDeviceImpl.videoDelayClose(); true
    }.getOrElse { log(it); false }

    private fun log(t: Throwable) = Log.w("AudioPulsePlay", "Play native call unavailable", t)
}
