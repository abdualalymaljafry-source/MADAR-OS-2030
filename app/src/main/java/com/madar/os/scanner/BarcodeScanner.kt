package com.madar.os.scanner

import android.graphics.Bitmap
import androidx.camera.core.ImageProxy
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

class BarcodeScanner {
    private val scanner = BarcodeScanning.getClient()

    suspend fun scan(imageProxy: ImageProxy): String? = suspendCancellableCoroutine { cont ->
        val mediaImage = imageProxy.image
        if (mediaImage == null) {
            cont.resume(null)
            return@suspendCancellableCoroutine
        }
        val input = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)
        scanner.process(input)
            .addOnSuccessListener { barcodes ->
                val first = barcodes.firstOrNull {
                    it.format == Barcode.FORMAT_EAN_13 ||
                        it.format == Barcode.FORMAT_EAN_8 ||
                        it.format == Barcode.FORMAT_QR_CODE
                }
                cont.resume(first?.rawValue)
            }
            .addOnFailureListener { cont.resume(null) }
            .addOnCompleteListener { imageProxy.close() }
    }

    suspend fun scan(bitmap: Bitmap): String? = suspendCancellableCoroutine { cont ->
        val input = InputImage.fromBitmap(bitmap, 0)
        scanner.process(input)
            .addOnSuccessListener { barcodes -> cont.resume(barcodes.firstOrNull()?.rawValue) }
            .addOnFailureListener { cont.resume(null) }
    }
}
