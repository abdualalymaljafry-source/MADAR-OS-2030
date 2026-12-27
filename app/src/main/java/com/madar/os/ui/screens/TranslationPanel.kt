package com.madar.os.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.madar.os.translation.MlKitTranslationEngine
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

/** Explicit download, offline inference, and opt-in history storage. Never saves errors as translations. */
@Composable
fun TranslationPanel(
    arabic: Boolean,
    enabled: Boolean = true,
    onSave: suspend (String, String, String, String) -> Unit
) {
    fun tr(a: String, e: String) = if (arabic) a else e
    val engine = remember { MlKitTranslationEngine() }
    val scope = rememberCoroutineScope()
    var source by remember { mutableStateOf("ar") }
    var target by remember { mutableStateOf("en") }
    var input by remember { mutableStateOf("") }
    var output by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }
    var ocrBusy by remember { mutableStateOf(false) }
    var ready by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }
    var saved by remember { mutableStateOf(false) }
    val languages = listOf(
        "ar" to tr("العربية", "Arabic"), "en" to tr("الإنجليزية", "English"),
        "fr" to tr("الفرنسية", "French"), "es" to tr("الإسبانية", "Spanish"),
        "de" to tr("الألمانية", "German"), "tr" to tr("التركية", "Turkish"),
        "fa" to tr("الفارسية", "Persian"), "ur" to tr("الأردية", "Urdu"),
        "id" to tr("الإندونيسية", "Indonesian"), "ru" to tr("الروسية", "Russian"),
        "zh" to tr("الصينية", "Chinese")
    )
    fun resetResult() { output = null; saved = false; message = "" }
    LaunchedEffect(source, target) {
        ready = false
        try {
            engine.refreshInstalledPacks()
            ready = engine.isReady(source, target)
        } catch (e: CancellationException) { throw e }
        catch (_: Exception) { message = tr("تعذر التحقق من النموذج", "Could not check language model") }
    }
    ElevatedCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(tr("ترجمة النصوص", "Text translation"), style = MaterialTheme.typography.titleMedium)
            Text(tr("ترجمة على الجهاز بعد تنزيل النماذج. التنزيل عبر Wi-Fi فقط؛ قد تبلغ الحزمة نحو 30 ميغابايت لكل لغة. ترجمة آلية من Google ML Kit وقد تحتاج مراجعة.", "On-device translation after downloading models. Wi-Fi only; a language model may be about 30 MB. Machine translation by Google ML Kit; verify important text."))
            LanguageChoice(tr("من", "From"), source, languages, !busy && !ocrBusy) {
                source = it; ready = false; resetResult()
            }
            LanguageChoice(tr("إلى", "To"), target, languages, !busy && !ocrBusy) {
                target = it; ready = false; resetResult()
            }
            OcrInputPanel(arabic, enabled && !busy, { ocrBusy = it }) { extracted, language ->
                input = extracted; source = language; resetResult()
            }
            OutlinedTextField(input, { input = it.take(2000); resetResult() },
                enabled = !busy && !ocrBusy, label = { Text(tr("النص", "Text")) },
                modifier = Modifier.fillMaxWidth(), minLines = 2)
            if (source == target) Text(tr("اختر لغتين مختلفتين", "Choose different languages"))
            else if (!ready) {
                OutlinedButton(enabled = enabled && !busy && !ocrBusy, onClick = {
                    busy = true; resetResult()
                    scope.launch {
                        try {
                            engine.download(source, target)
                            ready = engine.isReady(source, target)
                            message = if (ready) tr("النموذج جاهز", "Model ready") else tr("النموذج غير جاهز", "Model not ready")
                        } catch (e: CancellationException) { throw e }
                        catch (_: Exception) { message = tr("تعذر تنزيل النموذج. تحقق من Wi-Fi وأعد المحاولة.", "Download failed. Check Wi-Fi and retry.") }
                        finally { busy = false }
                    }
                }, modifier = Modifier.fillMaxWidth()) { Text(tr("تنزيل النموذج عبر Wi-Fi", "Download model over Wi-Fi")) }
            }
            Button(enabled = enabled && ready && !busy && !ocrBusy && source != target && input.isNotBlank(), onClick = {
                busy = true; resetResult()
                scope.launch {
                    try {
                        val translated = engine.translate(input, source, target)
                        check(translated.isNotBlank())
                        output = translated
                    } catch (e: CancellationException) { throw e }
                    catch (_: Exception) {
                        message = tr("تعذرت الترجمة؛ تحقق من النموذج وأعد المحاولة", "Translation failed; check the model and retry")
                        ready = false
                    } finally { busy = false }
                }
            }, modifier = Modifier.fillMaxWidth()) { Text(tr("ترجم دون اتصال", "Translate offline")) }
            if (busy) LinearProgressIndicator(Modifier.fillMaxWidth())
            output?.let { translated ->
                SelectionContainer { Text(translated, style = MaterialTheme.typography.bodyLarge) }
                OutlinedButton(enabled = enabled && !busy && !ocrBusy && !saved, onClick = {
                    busy = true
                    scope.launch {
                        try {
                            onSave(input, translated, source, target)
                            saved = true
                            message = tr("حُفظت الترجمة محليًا", "Translation saved locally")
                        } catch (e: CancellationException) { throw e }
                        catch (_: Exception) { message = tr("تعذر الحفظ؛ بقي النص ظاهرًا", "Save failed; the result remains visible") }
                        finally { busy = false }
                    }
                }, modifier = Modifier.fillMaxWidth()) { Text(tr("حفظ الترجمة", "Save translation")) }
            }
            if (message.isNotBlank()) Text(message, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun LanguageChoice(label: String, selected: String, choices: List<Pair<String, String>>,
                           enabled: Boolean, onSelect: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        OutlinedButton(enabled = enabled, modifier = Modifier.fillMaxWidth(), onClick = { expanded = true }) {
            Text("$label: " + choices.first { it.first == selected }.second)
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            choices.forEach { (code, name) ->
                DropdownMenuItem(text = { Text(name) }, onClick = { expanded = false; onSelect(code) })
            }
        }
    }
}
