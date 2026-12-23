package com.audiopulse.play.audio

import kotlin.math.sqrt

data class SyncResult(val offsetMs: Int, val confidence: Int, val message: String)

/** Lightweight normalized cross-correlation for mono PCM windows. */
class AudioSyncEngine(private val sampleRate: Int = 48_000) {
    fun measure(officialPcm: FloatArray, ipAudioPcm: FloatArray): SyncResult {
        if (officialPcm.isEmpty() || ipAudioPcm.isEmpty()) {
            return SyncResult(0, 0, "شغّل الصوت الرسمي وIP Audio أولًا لبدء القياس")
        }
        val maxLag = minOf(sampleRate * 12 / 10, minOf(officialPcm.size, ipAudioPcm.size) / 3)
        var bestLag = 0
        var best = -2.0
        for (lag in -maxLag..maxLag step 240) {
            val score = correlation(officialPcm, ipAudioPcm, lag)
            if (score > best) { best = score; bestLag = lag }
        }
        val offsetMs = bestLag * 1000 / sampleRate
        val confidence = ((best.coerceIn(0.0, 1.0)) * 100).toInt()
        return SyncResult(offsetMs, confidence, "فرق التوقيت: ${offsetMs / 1000.0} ثانية • الثقة: $confidence%")
    }

    private fun correlation(a: FloatArray, b: FloatArray, lag: Int): Double {
        val startA = if (lag >= 0) lag else 0
        val startB = if (lag < 0) -lag else 0
        val n = minOf(a.size - startA, b.size - startB).coerceAtMost(sampleRate * 2)
        if (n < sampleRate / 4) return -1.0
        var dot = 0.0; var aa = 0.0; var bb = 0.0
        for (i in 0 until n step 8) {
            val x = a[startA + i].toDouble(); val y = b[startB + i].toDouble()
            dot += x * y; aa += x * x; bb += y * y
        }
        return if (aa == 0.0 || bb == 0.0) -1.0 else dot / sqrt(aa * bb)
    }
}
