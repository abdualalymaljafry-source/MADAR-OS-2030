package com.madar.os.ocr

import android.content.Context
import android.graphics.Bitmap
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import com.googlecode.tesseract.android.TessBaseAPI
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.coroutines.resume

class OcrEngine(private val context: Context) {

    private val tessDataDir = File(context.filesDir, "tessdata").apply { mkdirs() }

    suspend fun recognizeArabic(bitmap: Bitmap): String = withContext(Dispatchers.Default) {
        ensureTrainedData("ara")
        val tess = TessBaseAPI()
        try {
            tess.init(tessDataDir.parentFile!!.absolutePath, "ara")
            tess.setImage(bitmap)
            tess.utF8Text
        } finally {
            tess.recycle()
        }
    }

    suspend fun recognizeLatin(bitmap: Bitmap): String = suspendCancellableCoroutine { cont ->
        val image = InputImage.fromBitmap(bitmap, 0)
        TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
            .process(image)
            .addOnSuccessListener { cont.resume(it.text) }
            .addOnFailureListener { cont.resume("") }
    }

    suspend fun recognize(bitmap: Bitmap): String {
        val ar = recognizeArabic(bitmap)
        return if (ar.isNotBlank()) ar else recognizeLatin(bitmap)
    }

    private fun ensureTrainedData(lang: String) {
        val target = File(tessDataDir, "$lang.traineddata")
        if (target.exists()) return
        context.assets.open("tessdata/$lang.traineddata").use { inp ->
            target.outputStream().use { out -> inp.copyTo(out) }
        }
    }
}
