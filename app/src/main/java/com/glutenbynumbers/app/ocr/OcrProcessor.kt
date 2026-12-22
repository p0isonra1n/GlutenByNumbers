package com.glutenbynumbers.app.ocr

import android.content.Context
import android.net.Uri
import android.os.SystemClock
import androidx.annotation.OptIn
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.TextRecognizer
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import java.io.Closeable
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicLong

/**
 * CameraX ImageAnalysis.Analyzer that runs bundled on-device ML Kit Latin OCR
 * on live camera frames with throttling and safe lifecycle cleanup.
 */
class IngredientImageAnalyzer(
    private val isPaused: () -> Boolean,
    private val onTextRecognized: (cleanedText: String) -> Unit,
    private val onError: (String) -> Unit,
    private val minIntervalMs: Long = 550L
) : ImageAnalysis.Analyzer, Closeable {

    private val recognizer: TextRecognizer =
        TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
    private val isBusy = AtomicBoolean(false)
    private val isClosed = AtomicBoolean(false)
    private val lastAnalyzedMs = AtomicLong(0L)

    @OptIn(ExperimentalGetImage::class)
    override fun analyze(imageProxy: ImageProxy) {
        if (isClosed.get() || isPaused()) {
            imageProxy.close()
            return
        }

        val now = SystemClock.elapsedRealtime()
        if (now - lastAnalyzedMs.get() < minIntervalMs || !isBusy.compareAndSet(false, true)) {
            imageProxy.close()
            return
        }

        val mediaImage = imageProxy.image
        if (mediaImage == null) {
            isBusy.set(false)
            imageProxy.close()
            return
        }

        lastAnalyzedMs.set(now)
        val inputImage = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)

        recognizer.process(inputImage)
            .addOnSuccessListener { visionText ->
                if (!isClosed.get() && !isPaused()) {
                    val cleaned = OcrTextCleaner.clean(visionText.text)
                    onTextRecognized(cleaned)
                }
            }
            .addOnFailureListener { exc ->
                if (!isClosed.get()) {
                    onError(exc.localizedMessage ?: "Unable to read text from camera frame.")
                }
            }
            .addOnCompleteListener {
                isBusy.set(false)
                imageProxy.close()
            }
    }

    override fun close() {
        if (isClosed.compareAndSet(false, true)) {
            recognizer.close()
        }
    }
}

/**
 * Runs one-shot on-device OCR on an image selected from the device photo library.
 */
object PhotoOcrProcessor {
    fun recognizeFromUri(
        context: Context,
        uri: Uri,
        onSuccess: (cleanedText: String) -> Unit,
        onError: (String) -> Unit
    ) {
        val inputImage = try {
            InputImage.fromFilePath(context, uri)
        } catch (exc: Exception) {
            onError(exc.localizedMessage ?: "Could not open selected image.")
            return
        }

        val recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
        recognizer.process(inputImage)
            .addOnSuccessListener { visionText ->
                onSuccess(OcrTextCleaner.clean(visionText.text))
            }
            .addOnFailureListener { exc ->
                onError(exc.localizedMessage ?: "OCR failed on selected image.")
            }
            .addOnCompleteListener {
                recognizer.close()
            }
    }
}
