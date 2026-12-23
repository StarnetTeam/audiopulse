package com.tec.tvservice

/** Minimal compatibility surface matching the native registration target found in DTVPlayer. */
object TVDeviceImpl {
    private var loaded = false

    fun ensureLoaded(): Boolean {
        if (loaded) return true
        return runCatching {
            System.loadLibrary("jnitvmboxdevice")
            loaded = true
            true
        }.getOrDefault(false)
    }

    @JvmStatic external fun native_switch_dtv_audio(index: Int)
    @JvmStatic external fun native_video_delay_ms(delayMs: Int)
    @JvmStatic external fun native_video_delay_close()

    fun switchDtvAudio(index: Int) = native_switch_dtv_audio(index)
    fun videoDelayMs(delayMs: Int) = native_video_delay_ms(delayMs)
    fun videoDelayClose() = native_video_delay_close()
}
