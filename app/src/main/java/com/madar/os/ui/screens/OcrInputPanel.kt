package com.madar.os.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.madar.os.ocr.OcrEngine
import com.madar.os.scanner.readLocalImage
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** OCR uses already-pinned Tesseract models and never uploads the selected image. */
@Composable
internal fun OcrInputPanel(arabic: Boolean, enabled: Boolean, onBusy: (Boolean) -> Unit, onText: (String, String) -> Unit) {
    fun tr(a: String, e: String) = if (arabic) a else e
    val context = LocalContext.current
    val engine = remember(context) { OcrEngine(context) }
    val scope = rememberCoroutineScope()
    var language by remember { mutableStateOf("ara") }
    var installed by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("") }
    LaunchedEffect(language) {
        installed = false
        try { installed = engine.isPackInstalled(language) }
        catch(e: CancellationException) { throw e }
        catch(_: Exception) { message = tr("تعذر التحقق من الحزمة", "Model check failed") }
    }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null && installed && !busy) {
            busy = true; onBusy(true)
            message = ""
            val selected = language
            scope.launch {
                try {
                    val bitmap = withContext(Dispatchers.IO) { readLocalImage(context, uri) }
                    val text = try {
                        if (selected == "ara") engine.recognizeArabic(bitmap) else engine.recognizeLatin(bitmap)
                    } finally { bitmap.recycle() }
                    if (text.isBlank()) message = tr("لم يُكتشف نص. جرّب صورة أوضح.", "No text found. Try a clearer image.")
                    else {
                        onText(text.take(2000), if (selected == "ara") "ar" else "en")
                        message = if (text.length > 2000) tr("استُخرج أول ٢٠٠٠ حرف؛ راجع النص قبل الترجمة.", "First 2,000 characters extracted; review before translating.")
                        else tr("استُخرج النص محليًا؛ راجعه قبل الترجمة.", "Text extracted locally; review before translating.")
                    }
                } catch(e: CancellationException) { throw e }
                catch(_: Exception) { message = tr("تعذرت قراءة الصورة", "Image recognition failed") }
                finally { busy = false; onBusy(false) }
            }
        }
    }
    Text(tr("استخراج نص من صورة", "Extract text from image"), style = MaterialTheme.typography.titleSmall)
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilterChip(language == "ara", { language = "ara"; message = "" }, { Text(tr("العربية", "Arabic")) }, enabled = enabled && !busy)
        FilterChip(language == "eng", { language = "eng"; message = "" }, { Text(tr("الإنجليزية", "English")) }, enabled = enabled && !busy)
    }
    if (!installed) OutlinedButton(enabled = enabled && !busy, modifier = Modifier.fillMaxWidth(), onClick = {
        val selected = language
        busy = true; onBusy(true); message = ""
        scope.launch {
            try { engine.downloadPack(selected); installed = engine.isPackInstalled(selected) }
            catch(e: CancellationException) { throw e }
            catch(_: Exception) { message = tr("فشل تنزيل الحزمة أو تحقق سلامتها", "Model download or integrity check failed") }
            finally { busy = false; onBusy(false) }
        }
    }) { Text(tr("تنزيل حزمة OCR الاختيارية", "Download optional OCR model") + if(language == "ara") " (1.43 MB)" else " (4.11 MB)") }
    OutlinedButton(enabled = enabled && installed && !busy, modifier = Modifier.fillMaxWidth(), onClick = { picker.launch("image/*") }) {
        Text(tr("اختر صورة واقرأها دون اتصال", "Choose image and read offline"))
    }
    if (busy) LinearProgressIndicator(Modifier.fillMaxWidth())
    if (message.isNotBlank()) Text(message, style = MaterialTheme.typography.bodySmall)
}
