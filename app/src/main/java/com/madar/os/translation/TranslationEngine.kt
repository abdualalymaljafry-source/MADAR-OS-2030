package com.madar.os.translation

import android.content.Context
import java.io.File

interface TranslationEngine {
    suspend fun translate(text: String, source: String, target: String): String
    fun isReady(source: String, target: String): Boolean
    fun installedPacks(): List<String>
}

/**
 * ONNX-based translation engine.
 * Models are downloaded on-demand to filesDir/models/<src>-<tgt>/
 * Required files per pack: encoder.onnx, decoder.onnx, vocab.json
 */
class OnnxTranslationEngine(private val context: Context) : TranslationEngine {

    private val modelsDir = File(context.filesDir, "models").apply { mkdirs() }

    override fun installedPacks(): List<String> =
        modelsDir.listFiles()?.filter { it.isDirectory }?.map { it.name } ?: emptyList()

    override fun isReady(source: String, target: String): Boolean = false

    override suspend fun translate(text: String, source: String, target: String): String {
        throw UnsupportedOperationException("ONNX inference is not implemented; use ML Kit")
    }
}
