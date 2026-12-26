package com.madar.os.scanner

import android.graphics.Bitmap
import androidx.camera.core.ImageProxy
import com.google.zxing.BinaryBitmap
import com.google.zxing.MultiFormatReader
import com.google.zxing.PlanarYUVLuminanceSource
import com.google.zxing.RGBLuminanceSource
import com.google.zxing.ReaderException
import com.google.zxing.common.HybridBinarizer
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** First-run offline decoder. No Play Services model or network request is required. */
class BarcodeScanner {
    suspend fun scan(imageProxy:ImageProxy):String? = withContext(Dispatchers.Default) {
        try {
            val width=imageProxy.width
            val height=imageProxy.height
            require(width>0 && height>0 && width.toLong()*height<=16_000_000L)
            val plane=imageProxy.planes.firstOrNull() ?: return@withContext null
            val buffer=plane.buffer.duplicate()
            val base=buffer.position()
            val y=ByteArray(width*height)
            for(row in 0 until height)for(col in 0 until width){
                val offset=base+row*plane.rowStride+col*plane.pixelStride
                if(offset>=buffer.limit()) return@withContext null
                y[row*width+col]=buffer.get(offset)
            }
            val source=PlanarYUVLuminanceSource(y,width,height,0,0,width,height,false)
            decode(source)
        } finally {imageProxy.close()}
    }

    suspend fun scan(bitmap:Bitmap):String? = withContext(Dispatchers.Default) {
        val width=bitmap.width;val height=bitmap.height
        require(width>0&&height>0&&width.toLong()*height<=16_000_000L)
        val pixels=IntArray(width*height)
        bitmap.getPixels(pixels,0,width,0,0,width,height)
        decode(RGBLuminanceSource(width,height,pixels))
    }

    private fun decode(source:com.google.zxing.LuminanceSource):String? {
        val reader=MultiFormatReader()
        val hints=mapOf<com.google.zxing.DecodeHintType,Any>(
            com.google.zxing.DecodeHintType.TRY_HARDER to true,
            com.google.zxing.DecodeHintType.POSSIBLE_FORMATS to listOf(
                com.google.zxing.BarcodeFormat.EAN_13,com.google.zxing.BarcodeFormat.EAN_8,
                com.google.zxing.BarcodeFormat.UPC_A,com.google.zxing.BarcodeFormat.UPC_E,
                com.google.zxing.BarcodeFormat.QR_CODE
            )
        )
        return try { reader.decode(BinaryBitmap(HybridBinarizer(source)),hints).text }
        catch(_:ReaderException){null}
        finally{reader.reset()}
    }
}
