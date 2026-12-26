package com.screendistance.app.domain

import kotlin.math.hypot

/**
 * Intrinsic optical parameters extracted from Camera2 [CameraCharacteristics] for the front camera.
 */
data class CameraIntrinsics(
    val focalLengthMm: Float,
    val sensorWidthMm: Float,
    val sensorHeightMm: Float
) {
    companion object {
        /** Reasonable fallback for typical modern Android front cameras (~26mm equivalent). */
        val DEFAULT_FRONT = CameraIntrinsics(
            focalLengthMm = 3.2f,
            sensorWidthMm = 4.8f,
            sensorHeightMm = 3.6f
        )
    }
}

/**
 * Estimates eye-to-screen distance in centimeters using a pinhole camera model
 * combined with inter-pupillary distance (IPD) and face-width fallback, plus
 * median + exponential moving average smoothing.
 *
 * 100% on-device math; zero network traffic.
 */
class DistanceEstimator(
    private val averageIpdCm: Float = DEFAULT_ADULT_IPD_CM,
    private val averageFaceWidthCm: Float = DEFAULT_FACE_WIDTH_CM,
    private val emaAlpha: Float = 0.35f,
    private val medianWindowSize: Int = 3
) {
    private val recentRawSamples = ArrayDeque<Float>()
    private var smoothedCm: Float? = null

    /**
     * Computes raw (unsmoothed) distance in cm from detected eye coordinates or face width.
     *
     * @param imageWidthPx Upright image width in pixels (matching landmark coordinate space).
     * @param imageHeightPx Upright image height in pixels (matching landmark coordinate space).
     * @param intrinsics Front camera focal length and physical sensor dimensions.
     * @param leftEyeX Left eye landmark X in pixels (optional).
     * @param leftEyeY Left eye landmark Y in pixels (optional).
     * @param rightEyeX Right eye landmark X in pixels (optional).
     * @param rightEyeY Right eye landmark Y in pixels (optional).
     * @param faceBoxWidthPx Bounding box width of the detected face in pixels.
     * @param calibrationFactor User-adjustable multiplier (default 1.0f).
     */
    fun estimateRawDistanceCm(
        imageWidthPx: Int,
        imageHeightPx: Int,
        intrinsics: CameraIntrinsics,
        leftEyeX: Float? = null,
        leftEyeY: Float? = null,
        rightEyeX: Float? = null,
        rightEyeY: Float? = null,
        faceBoxWidthPx: Float? = null,
        calibrationFactor: Float = 1.0f
    ): Float? {
        if (imageWidthPx <= 0 || imageHeightPx <= 0) return null
        if (intrinsics.focalLengthMm <= 0f || intrinsics.sensorWidthMm <= 0f || intrinsics.sensorHeightMm <= 0f) {
            return null
        }

        // Match physical sensor short/long side to upright image orientation
        val sensorLongMm = maxOf(intrinsics.sensorWidthMm, intrinsics.sensorHeightMm)
        val sensorShortMm = minOf(intrinsics.sensorWidthMm, intrinsics.sensorHeightMm)
        val isPortrait = imageHeightPx >= imageWidthPx

        val effectiveSensorWidthMm = if (isPortrait) sensorShortMm else sensorLongMm
        val focalLengthPx = (intrinsics.focalLengthMm / effectiveSensorWidthMm) * imageWidthPx

        val ipdEstimate = if (leftEyeX != null && leftEyeY != null && rightEyeX != null && rightEyeY != null) {
            val eyeDistancePx = hypot(
                (rightEyeX - leftEyeX).toDouble(),
                (rightEyeY - leftEyeY).toDouble()
            ).toFloat()
            if (eyeDistancePx >= MIN_EYE_DISTANCE_PX) {
                (focalLengthPx * averageIpdCm) / eyeDistancePx
            } else {
                null
            }
        } else {
            null
        }

        val faceEstimate = if (faceBoxWidthPx != null && faceBoxWidthPx >= MIN_FACE_WIDTH_PX) {
            (focalLengthPx * averageFaceWidthCm) / faceBoxWidthPx
        } else {
            null
        }

        val combined = when {
            ipdEstimate != null && faceEstimate != null -> ipdEstimate * 0.8f + faceEstimate * 0.2f
            ipdEstimate != null -> ipdEstimate
            faceEstimate != null -> faceEstimate
            else -> return null
        }

        val calibrated = combined * calibrationFactor.coerceIn(0.5f, 2.0f)
        return calibrated.coerceIn(MIN_DISTANCE_CM, MAX_DISTANCE_CM)
    }

    /**
     * Feeds a raw distance reading into the outlier-resistant median + EMA filter.
     */
    fun smooth(rawDistanceCm: Float): Float {
        val clamped = rawDistanceCm.coerceIn(MIN_DISTANCE_CM, MAX_DISTANCE_CM)
        recentRawSamples.addLast(clamped)
        while (recentRawSamples.size > medianWindowSize) {
            recentRawSamples.removeFirst()
        }

        val sorted = recentRawSamples.sorted()
        val median = sorted[sorted.size / 2]

        val previous = smoothedCm
        val updated = if (previous == null) {
            median
        } else {
            emaAlpha * median + (1f - emaAlpha) * previous
        }
        smoothedCm = updated
        return updated
    }

    fun reset() {
        recentRawSamples.clear()
        smoothedCm = null
    }

    companion object {
        const val DEFAULT_ADULT_IPD_CM = 6.3f
        const val DEFAULT_FACE_WIDTH_CM = 14.5f
        const val MIN_EYE_DISTANCE_PX = 8f
        const val MIN_FACE_WIDTH_PX = 20f
        const val MIN_DISTANCE_CM = 8f
        const val MAX_DISTANCE_CM = 150f

        /**
         * Calculates a new calibration multiplier when the user holds the device at a known
         * reference distance (default 30 cm).
         */
        fun computeCalibrationFactor(
            knownDistanceCm: Float,
            measuredUnscaledCm: Float
        ): Float {
            if (knownDistanceCm <= 0f || measuredUnscaledCm <= 0f) return 1.0f
            return (knownDistanceCm / measuredUnscaledCm).coerceIn(0.5f, 2.0f)
        }
    }
}
