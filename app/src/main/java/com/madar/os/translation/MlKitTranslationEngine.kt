package com.madar.os.translation

import com.google.android.gms.tasks.Task
import com.google.mlkit.common.model.DownloadConditions
import com.google.mlkit.common.model.RemoteModelManager
import com.google.mlkit.nl.translate.TranslateLanguage
import com.google.mlkit.nl.translate.TranslateRemoteModel
import com.google.mlkit.nl.translate.Translation
import com.google.mlkit.nl.translate.TranslatorOptions
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

/** Real on-device translation. Model downloads are explicit, and restricted to Wi-Fi. */
class MlKitTranslationEngine : TranslationEngine {
    @Volatile private var downloaded = emptySet<String>()

    suspend fun refreshInstalledPacks(): List<String> {
        downloaded = RemoteModelManager.getInstance()
            .getDownloadedModels(TranslateRemoteModel::class.java)
            .awaitResult().map { it.language }.toSet()
        return installedPacks()
    }

    override fun installedPacks(): List<String> = downloaded.sorted()

    override fun isReady(source: String, target: String): Boolean {
        val from = language(source)
        val to = language(target)
        return from != to && listOf(from, to).all { it == TranslateLanguage.ENGLISH || it in downloaded }
    }

    suspend fun download(source: String, target: String) {
        val from = language(source)
        val to = language(target)
        require(from != to) { "Select two different languages" }
        val translator = Translation.getClient(
            TranslatorOptions.Builder().setSourceLanguage(from).setTargetLanguage(to).build()
        )
        try {
            translator.downloadModelIfNeeded(DownloadConditions.Builder().requireWifi().build()).awaitResult()
            refreshInstalledPacks()
        } finally {
            translator.close()
        }
    }

    override suspend fun translate(text: String, source: String, target: String): String {
        val from = language(source)
        val to = language(target)
        require(text.isNotBlank()) { "Empty text" }
        require(from != to) { "Select two different languages" }
        refreshInstalledPacks()
        check(isReady(from, to)) { "Language model not installed" }
        val translator = Translation.getClient(
            TranslatorOptions.Builder().setSourceLanguage(from).setTargetLanguage(to).build()
        )
        return try {
            translator.translate(text).awaitResult()
        } finally {
            translator.close()
        }
    }

    private fun language(code: String): String {
        val normalized = when (val value = code.trim().lowercase()) {
            "arabic" -> "ar"
            "english" -> "en"
            else -> value
        }
        return TranslateLanguage.fromLanguageTag(normalized)
            ?: throw IllegalArgumentException("Unsupported language: $code")
    }
}

private suspend fun <T> Task<T>.awaitResult(): T = suspendCancellableCoroutine { continuation ->
    addOnSuccessListener { if (continuation.isActive) continuation.resume(it) }
    addOnFailureListener { if (continuation.isActive) continuation.resumeWithException(it) }
    addOnCanceledListener { continuation.cancel() }
}
