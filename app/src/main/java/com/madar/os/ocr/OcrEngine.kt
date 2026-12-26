package com.madar.os.ocr

import android.content.Context
import android.graphics.Bitmap
import com.google.android.gms.common.moduleinstall.ModuleInstall
import com.google.android.gms.tasks.Task
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import com.googlecode.tesseract.android.TessBaseAPI
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.io.File
import java.net.URL
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import java.security.MessageDigest
import javax.net.ssl.HttpsURLConnection
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/** Optional models must be downloaded explicitly; the APK excludes traineddata and bundled TFLite. */
class OcrEngine(context: Context) {
    private val app = context.applicationContext
    private val tessDataDir = File(app.filesDir, "tessdata")
    private data class Pack(val bytes: Long, val sha256: String)
    private val packs = mapOf(
        "ara" to Pack(1432056,"e3206d3dc87fd50c24a0fb9f01838615911d25168f4e64415244b67d2bb3e729"),
        "eng" to Pack(4113088,"7d4322bd2a7749724879683fc3912cb542f19906c83bcc1a52132556427170b2")
    )
    private val base = "https://raw.githubusercontent.com/abdualalymaljafry-source/MADAR-OS-2030/a2aee89662330fd6f5b317b2dee8bdb22e130945/app/src/main/assets/tessdata/"

    suspend fun isPackInstalled(language: String): Boolean = withContext(Dispatchers.IO) {
        val pack = requireNotNull(packs[language])
        matches(File(tessDataDir, "$language.traineddata"),pack)
    }

    // Call only as an explicit user-approved download; never from recognition or startup.
    suspend fun downloadPack(language: String) = withContext(Dispatchers.IO) {
        val pack = requireNotNull(packs[language])
        check(tessDataDir.isDirectory || tessDataDir.mkdirs())
        val target = File(tessDataDir,"$language.traineddata")
        if(matches(target,pack)) return@withContext
        val temporary = File.createTempFile("ocr-", ".part", tessDataDir)
        try {
            val connection = URL(base+"$language.traineddata").openConnection() as HttpsURLConnection
            try {
                connection.instanceFollowRedirects=false
                connection.connectTimeout=15000
                connection.readTimeout=30000
                connection.setRequestProperty("Accept-Encoding","identity")
                check(connection.responseCode==200) {"Model download unavailable"}
                check(connection.contentLengthLong<0 || connection.contentLengthLong==pack.bytes)
                connection.inputStream.use { input ->
                    temporary.outputStream().use { out ->
                        val buffer=ByteArray(8192)
                        var total=0L
                        while(true) {
                            val n=input.read(buffer)
                            if(n<0)break
                            total+=n
                            check(total<=pack.bytes) {"Model exceeds expected size"}
                            out.write(buffer,0,n)
                        }
                    }
                }
                check(matches(temporary,pack)) {"Model integrity check failed"}
                Files.move(temporary.toPath(),target.toPath(),StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING)
            } finally { connection.disconnect() }
        } finally { temporary.delete() }
        Unit
    }

    private fun matches(file:File,pack:Pack):Boolean {
        if(!file.isFile||file.length()!=pack.bytes)return false
        val digest=MessageDigest.getInstance("SHA-256")
        file.inputStream().use{input->
            val buffer=ByteArray(8192)
            while(true){val n=input.read(buffer);if(n<0)break;digest.update(buffer,0,n)}
        }
        return digest.digest().joinToString(""){ "%02x".format(it.toInt() and 255) }==pack.sha256
    }

    private suspend fun recognizeTesseract(bitmap:Bitmap,language:String):String = withContext(Dispatchers.IO) {
        check(isPackInstalled(language)) {"Install the verified $language OCR model first"}
        val tess=TessBaseAPI()
        try {
            check(tess.init(tessDataDir.parentFile!!.absolutePath,language)) {"Could not initialize Tesseract"}
            tess.setImage(bitmap)
            tess.utF8Text
        } finally {tess.recycle()}
    }

    suspend fun recognizeArabic(bitmap:Bitmap):String = recognizeTesseract(bitmap,"ara")

    suspend fun recognizeLatin(bitmap: Bitmap): String {
        if(isPackInstalled("eng"))return recognizeTesseract(bitmap,"eng")
        val recognizer=TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
        try {
            // Do not trigger an implicit model download from an OCR request.
            check(ModuleInstall.getClient(app).areModulesAvailable(recognizer).awaitResult().areModulesAvailable()) {
                "Install the English OCR model first"
            }
            return recognizer.process(InputImage.fromBitmap(bitmap,0)).awaitResult().text
        } finally { recognizer.close() }
    }

    suspend fun recognize(bitmap:Bitmap):String {
        val ar=recognizeArabic(bitmap)
        return if(ar.isNotBlank()) ar else recognizeLatin(bitmap)
    }
}

private suspend fun <T> Task<T>.awaitResult():T = suspendCancellableCoroutine { c ->
    addOnSuccessListener { if(c.isActive)c.resume(it) }
    addOnFailureListener { if(c.isActive)c.resumeWithException(it) }
    addOnCanceledListener { c.cancel() }
}
