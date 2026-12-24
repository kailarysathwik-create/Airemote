package com.airremote.app.vision

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Matrix
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import com.airremote.app.core.model.HandLandmark
import com.google.mediapipe.framework.image.BitmapImageBuilder
import com.google.mediapipe.tasks.core.BaseOptions
import com.google.mediapipe.tasks.vision.core.RunningMode
import com.google.mediapipe.tasks.vision.handlandmarker.HandLandmarker
import com.google.mediapipe.tasks.vision.handlandmarker.HandLandmarkerResult

class MediaPipeHandsAnalyzer(
    private val context: Context,
    private val onResults: (List<HandLandmark>, Float, Long) -> Unit
) : ImageAnalysis.Analyzer {

    private var handLandmarker: HandLandmarker? = null
    private val landmarkDetector = HandLandmarkDetector()

    init {
        setupHandLandmarker()
    }

    private fun setupHandLandmarker() {
        try {
            val baseOptions = BaseOptions.builder()
                .setModelAssetPath("hand_landmarker.task")
                .setDelegate(com.google.mediapipe.tasks.core.Delegate.CPU)
                .build()

            val options = HandLandmarker.HandLandmarkerOptions.builder()
                .setBaseOptions(baseOptions)
                .setMinHandDetectionConfidence(0.5f)
                .setMinHandPresenceConfidence(0.5f)
                .setMinTrackingConfidence(0.5f)
                .setNumHands(1)
                .setRunningMode(RunningMode.IMAGE)
                .build()

            handLandmarker = HandLandmarker.createFromOptions(context, options)
            android.util.Log.i("MediaPipeHandsAnalyzer", "HandLandmarker initialized successfully with hand_landmarker.task")
        } catch (e: Exception) {
            android.util.Log.e("MediaPipeHandsAnalyzer", "Failed to initialize HandLandmarker: ${e.message}", e)
            handLandmarker = null
        }
    }

    override fun analyze(imageProxy: ImageProxy) {
        val startTime = System.currentTimeMillis()
        try {
            val bitmap = imageProxy.toBitmap()
            val rotationDegrees = imageProxy.imageInfo.rotationDegrees

            val matrix = Matrix().apply {
                postRotate(rotationDegrees.toFloat())
                postScale(-1f, 1f) // Mirror horizontal for natural front camera remote feel
            }

            val rotatedBitmap = Bitmap.createBitmap(
                bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true
            )

            if (handLandmarker != null) {
                val mpImage = BitmapImageBuilder(rotatedBitmap).build()
                val result: HandLandmarkerResult? = handLandmarker?.detect(mpImage)

                if (result != null && result.landmarks().isNotEmpty()) {
                    val rawList = result.landmarks()[0].mapIndexed { id, lm ->
                        HandLandmark(id, lm.x(), lm.y(), lm.z(), 1.0f)
                    }
                    val smoothedList = landmarkDetector.processAndSmooth(rawList)
                    val confidence = try {
                        result.handedness().firstOrNull()?.firstOrNull()?.score() ?: 0.95f
                    } catch (e: Exception) {
                        0.95f
                    }
                    val latencyMs = System.currentTimeMillis() - startTime
                    onResults(smoothedList, confidence, latencyMs)
                } else {
                    onResults(emptyList(), 0f, 0L)
                }
            } else {
                onResults(emptyList(), 0f, 0L)
            }
        } catch (e: Exception) {
            onResults(emptyList(), 0f, 0L)
        } finally {
            imageProxy.close()
        }
    }

    fun close() {
        handLandmarker?.close()
        handLandmarker = null
    }
}
