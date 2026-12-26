package com.music.bitchord.playback.audio

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.sqrt

/**
 * Lock-free, zero-allocation real-time audio analyzer that extracts
 * `[bass, mid, high, beatPulse]` from the active [DspChain] PCM stream.
 *
 * Only reads samples while [active] is true (i.e. while the minimized
 * equalizer is on screen), leaving the DSP chain untouched otherwise.
 */
object AudioBeatTap {

    @Volatile
    var active: Boolean = false

    private val _bands = MutableStateFlow(floatArrayOf(0f, 0f, 0f, 0f))
    val bands: StateFlow<FloatArray> = _bands.asStateFlow()

    private var lpBass = 0f
    private var lpMid = 0f
    private var bassAvg = 0.02f
    private var beatPulse = 0f
    private var smoothBass = 0f
    private var smoothMid = 0f
    private var smoothHigh = 0f

    private var sampleRate = 0
    private var bassCoef = 0f
    private var midCoef = 0f
    private var framesSincePublish = 0

    fun observe(block: AudioBlock, sr: Int) {
        if (!active || sr <= 0) return
        val frames = block.frameCount
        val channels = block.channelCount
        if (frames <= 0 || channels <= 0) return

        if (sr != sampleRate) {
            sampleRate = sr
            bassCoef = 1f - exp((-2.0 * Math.PI * 180.0 / sr).toFloat())
            midCoef = 1f - exp((-2.0 * Math.PI * 2200.0 / sr).toFloat())
            lpBass = 0f
            lpMid = 0f
        }

        val samples = block.samples
        var sumBass = 0f
        var sumMid = 0f
        var sumHigh = 0f

        for (f in 0 until frames) {
            val base = f * channels
            var mono = 0f
            for (c in 0 until channels) {
                mono += samples[base + c]
            }
            mono /= channels.toFloat()

            lpBass += bassCoef * (mono - lpBass)
            lpMid += midCoef * (mono - lpMid)
            val mid = lpMid - lpBass
            val high = mono - lpMid

            sumBass += lpBass * lpBass
            sumMid += mid * mid
            sumHigh += high * high
        }

        val inv = 1f / frames.toFloat()
        val rmsBass = (sqrt(sumBass * inv) * 2.8f).coerceIn(0f, 1f)
        val rmsMid = (sqrt(sumMid * inv) * 3.2f).coerceIn(0f, 1f)
        val rmsHigh = (sqrt(sumHigh * inv) * 4.2f).coerceIn(0f, 1f)

        bassAvg += 0.04f * (rmsBass - bassAvg)
        val onset = ((rmsBass - bassAvg * 1.18f) * 3.4f).coerceIn(0f, 1f)
        beatPulse = if (onset > beatPulse) onset else (beatPulse * 0.86f)

        smoothBass += 0.35f * (rmsBass - smoothBass)
        smoothMid += 0.32f * (rmsMid - smoothMid)
        smoothHigh += 0.30f * (rmsHigh - smoothHigh)

        framesSincePublish += frames
        val publishThreshold = (sr / 60).coerceAtLeast(256)
        if (framesSincePublish >= publishThreshold) {
            framesSincePublish = 0
            _bands.value = floatArrayOf(smoothBass, smoothMid, smoothHigh, beatPulse)
        }
    }

    fun reset() {
        lpBass = 0f
        lpMid = 0f
        bassAvg = 0.02f
        beatPulse = 0f
        smoothBass = 0f
        smoothMid = 0f
        smoothHigh = 0f
        framesSincePublish = 0
        if (_bands.value.any { abs(it) > 0.001f }) {
            _bands.value = floatArrayOf(0f, 0f, 0f, 0f)
        }
    }
}
