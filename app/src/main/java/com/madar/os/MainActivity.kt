package com.madar.os

import android.os.Bundle
import android.content.Context
import android.net.Uri
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.madar.os.scanner.OfflineBarcode
import com.madar.os.scanner.readLocalImage
import com.madar.core.Domain
import com.madar.core.BackupCrypto
import com.madar.core.StarterCatalog
import com.madar.os.catalog.CardCatalogLoader
import com.madar.os.ui.screens.TranslationPanel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream

private typealias Entry = Domain.Entry
private typealias Section = Domain.Section
private typealias EntryState = Domain.State

class MainActivity : ComponentActivity() {
    private lateinit var store: LocalStore
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        store = LocalStore(applicationContext)
        setContent { MadarApp(applicationContext, store) }
    }
    override fun onDestroy() {
        // The helper belongs to this activity; operations use structured composition coroutines.
        super.onDestroy()
    }
}

private val darkColors = darkColorScheme(
    primary=Color(0xFFD9B56D), onPrimary=Color(0xFF0B1120), background=Color(0xFF0B1120),
    surface=Color(0xFF172333), onSurface=Color(0xFFF6E9D4), onBackground=Color(0xFFF6E9D4),
    onSurfaceVariant=Color(0xFFB9C6D5), surfaceVariant=Color(0xFF233247), error=Color(0xFFFFABAB)
)
private val lightColors = lightColorScheme(
    primary=Color(0xFF826022), onPrimary=Color.White, background=Color(0xFFFAF8F3),
    surface=Color.White, onSurface=Color(0xFF142030), onBackground=Color(0xFF142030),
    surfaceVariant=Color(0xFFF0ECE2), onSurfaceVariant=Color(0xFF45566C), error=Color(0xFFAB2222)
)
private fun tr(ar:Boolean,a:String,e:String)=if(ar)a else e
private data class SectionLabel(val ar:String,val en:String,val glyph:String,val color:Long)
private val labels=mapOf(
    Section.AMANAH to SectionLabel("أمانة","Amanah","◈",0xFFE7C57E),
    Section.NAHDA to SectionLabel("نهضة","Nahda","↗",0xFFE1A96D),
    Section.LISAN to SectionLabel("لسان الأمة","Lisan","文",0xFF60C9BE),
    Section.IKTIFA to SectionLabel("اكتفاء","Iktifa","✳",0xFF9ACC85),
    Section.MADRASA to SectionLabel("مدرسة","Madrasa","▤",0xFF85ACFF),
    Section.AQL to SectionLabel("عقل الأمة","Aql","✦",0xFFB5A3FF),
    Section.WAQF to SectionLabel("وقف المستقبل","Waqf","◇",0xFFF1B4A2),
    Section.SADAQA to SectionLabel("صدقة مهارة","Skills","◎",0xFF91C7EA),
    Section.BASIRA to SectionLabel("بصيرة","Basira","▥",0xFFE7C57E)
)
private val sectionIcons=mapOf(
    Section.AMANAH to R.drawable.ic_wallet, Section.NAHDA to R.drawable.ic_trending_up,
    Section.LISAN to R.drawable.ic_languages, Section.IKTIFA to R.drawable.ic_sprout,
    Section.MADRASA to R.drawable.ic_graduation_cap, Section.AQL to R.drawable.ic_brain,
    Section.WAQF to R.drawable.ic_heart_handshake, Section.SADAQA to R.drawable.ic_users,
    Section.BASIRA to R.drawable.ic_scan_barcode
)
private fun sectionName(s:Section,ar:Boolean)=labels.getValue(s).let {tr(ar,it.ar,it.en)}
private fun subtitle(s:Section,ar:Boolean)= when(s) {
    Section.AMANAH -> tr(ar,"الدخل والمصروفات والأرصدة","Income, expenses and balances")
    Section.NAHDA -> tr(ar,"أهداف ومهام ومشاريع","Goals, tasks and projects")
    Section.LISAN -> tr(ar,"دفتر العبارات والترجمات المحفوظة","Saved phrases and translations")
    Section.IKTIFA -> tr(ar,"المخزون واحتياجات المنزل","Inventory and household needs")
    Section.MADRASA -> tr(ar,"بطاقات المراجعة والدروس","Study and review cards")
    Section.AQL -> tr(ar,"ملاحظات ومعرفة ومراجع","Notes and knowledge")
    Section.WAQF -> tr(ar,"سجلات المبادرات والأوقاف","Initiative and endowment records")
    Section.SADAQA -> tr(ar,"المهارات وفرص التطوع الشخصية","Skills and volunteer opportunities")
    Section.BASIRA -> tr(ar,"باركود وسجل منتجات شخصي","Barcode and personal product records")
}
private fun valueLabel(s:Section,ar:Boolean)=when(s) {
    Section.AMANAH -> tr(ar,"المبلغ","Amount")
    Section.IKTIFA -> tr(ar,"الكمية","Quantity")
    Section.LISAN -> tr(ar,"الترجمة المحفوظة (الإجابة)","Saved translation (answer)")
    Section.MADRASA -> tr(ar,"الإجابة المختصرة","Short answer")
    Section.BASIRA -> tr(ar,"رقم GTIN / الباركود","GTIN / barcode")
    else -> tr(ar,"المعلومة المختصرة (اختياري)","Short reference (optional)")
}

@Composable
private fun MadarApp(context:Context,store:LocalStore) {
    val prefs=remember {context.getSharedPreferences("madar-ui",Context.MODE_PRIVATE)}
    var ar by rememberSaveable { mutableStateOf(prefs.getBoolean("arabic",true)) }
    var dark by rememberSaveable { mutableStateOf(prefs.getBoolean("dark",true)) }
    var selectedSection by rememberSaveable { mutableStateOf<String?>(null) }
    val section=selectedSection?.let { Section.valueOf(it) }
    var query by rememberSaveable { mutableStateOf("") }
    var settings by rememberSaveable { mutableStateOf(false) }
    var editing by remember {mutableStateOf<Entry?>(null)}
    var creating by remember {mutableStateOf(false)}
    var deleting by remember {mutableStateOf<Entry?>(null)}
    var entries by remember {mutableStateOf<List<Entry>>(emptyList())}
    var starter by remember {mutableStateOf<List<StarterCatalog.Card>>(emptyList())}
    var starterLoading by remember {mutableStateOf(true)}
    var starterError by remember {mutableStateOf(false)}
    var starterRetry by remember {mutableIntStateOf(0)}
    var busy by remember {mutableStateOf(true)}
    var ready by remember {mutableStateOf(false)}
    var notice by remember {mutableStateOf("")}
    var scanValue by remember {mutableStateOf("")}
    var qrText by remember {mutableStateOf<String?>(null)}
    var financeFilter by rememberSaveable { mutableStateOf("all") }
    var productCode by rememberSaveable {mutableStateOf("")}
    var productConsent by remember {mutableStateOf<String?>(null)}
    var productBusy by remember {mutableStateOf(false)}
    var productResult by remember {mutableStateOf<ProductLookup.Result?>(null)}
    var backupMode by remember {mutableStateOf<String?>(null)}
    var pdfConfirm by remember {mutableStateOf(false)}
    var password by remember {mutableStateOf("")}
    val scope=rememberCoroutineScope()
    val snack=remember {SnackbarHostState()}
    fun refresh() {
        scope.launch {
            busy=true
            try { entries=withContext(Dispatchers.IO){store.all()}; ready=true; notice="" }
            catch(e:CancellationException){throw e}
            catch(_:Exception){ ready=false; notice=tr(ar,"تعذر فتح البيانات. لم تُحذف السجلات. أعد المحاولة أو استخدم نسخة احتياطية آمنة بعد التحقق.","Unable to open data. No records were deleted. Retry or recover from a verified backup.") }
            finally{busy=false}
        }
    }
    fun work(action:suspend ()->Unit) {
        scope.launch {
            busy=true
            try { action(); entries=withContext(Dispatchers.IO){store.all()}; ready=true }
            catch(e:CancellationException){throw e}
            catch(_:Exception){snack.showSnackbar(tr(ar,"تعذر إكمال العملية؛ راجع البيانات أو كلمة مرور النسخة الاحتياطية.","Operation failed; check the input or backup password."))}
            finally{busy=false}
        }
    }
    LaunchedEffect(Unit){refresh()}
    LaunchedEffect(starterRetry) {
        starterLoading=true; starterError=false
        try {starter=CardCatalogLoader.load(context)}
        catch(e:CancellationException){throw e}
        catch(_:Exception){starterError=true}
        finally{starterLoading=false}
    }
    BackHandler(enabled=settings||section!=null||query.isNotEmpty()) {
        if(settings) settings=false else if(section!=null){selectedSection=null;query=""} else query=""
    }
    val pickPhoto=rememberLauncherForActivityResult(ActivityResultContracts.GetContent()){uri:Uri? ->
        if(uri!=null) work {
            val scan=withContext(Dispatchers.IO){
                val bitmap=readLocalImage(context,uri)
                try {
                    val pixels=IntArray(bitmap.width*bitmap.height)
                    bitmap.getPixels(pixels,0,bitmap.width,0,0,bitmap.width,bitmap.height)
                    OfflineBarcode.decode(bitmap.width,bitmap.height,pixels)
                } finally { bitmap.recycle() }
            }
            if(!scan.product) { qrText=scan.text; return@work }
            val code=scan.text
            selectedSection=Section.BASIRA.name
            val match=entries.firstOrNull{it.section==Section.BASIRA&&it.value==code}
            scanValue=code
            productCode=code;productResult=null
            if(match!=null) { query=code; snack.showSnackbar(tr(ar,"وجدنا سجلًا محليًا","Local record found")) }
            else { query=""; editing=null; creating=true }
        }
    }
    var csvConfirm by remember { mutableStateOf(false) }
    var csvImport by remember { mutableStateOf<List<Entry>?>(null) }
    val createCsv=rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/csv")){uri ->
        if(uri!=null) work {
            withContext(Dispatchers.IO) {
                val bytes=com.madar.os.advanced.FinanceCsv.exportRows(store.all())
                context.contentResolver.openOutputStream(uri,"wt")?.use {it.write(bytes)} ?: error("CSV output")
            }
            snack.showSnackbar(tr(ar,"تم تصدير الملف","CSV exported"))
        }
    }
    val pickCsv=rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()){uri ->
        if(uri!=null) work {
            csvImport=withContext(Dispatchers.IO) {
                context.contentResolver.openInputStream(uri)?.use {com.madar.os.advanced.FinanceCsv.importRows(it)} ?: error("CSV input")
            }
        }
    }
    var grocyRows by remember { mutableStateOf<List<com.madar.os.advanced.GrocyStock.Row>?>(null) }
    val pickGrocy=rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()){uri ->
        if(uri!=null) work {
            grocyRows=withContext(Dispatchers.IO) {
                context.contentResolver.openInputStream(uri)?.use {com.madar.os.advanced.GrocyStock.read(it)} ?: error("Stock input")
            }
        }
    }
    val createBackup=rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/octet-stream")){uri ->
        val pass=password.toCharArray();password="";backupMode=null
        if(uri==null) pass.fill('\u0000') else work {
            try { withContext(Dispatchers.IO) {
                val bytes=store.backup(pass)
                context.contentResolver.openOutputStream(uri,"wt")?.use{it.write(bytes)}?:error("Output unavailable")
            };snack.showSnackbar(tr(ar,"تم حفظ نسخة مشفرة","Encrypted backup saved")) }
            finally { pass.fill('\u0000') }
        }
    }
    val createPdf=rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/pdf")){uri ->
        if(uri!=null) work {
            withContext(Dispatchers.IO) {
                context.contentResolver.openOutputStream(uri,"wt")?.use{PdfSummary.write(store.all(),ar,it)}?:error("Output unavailable")
            }
            snack.showSnackbar(tr(ar,"حُفظ الملخص","Summary saved"))
        }
    }
    val openBackup=rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()){uri ->
        val pass=password.toCharArray();password="";backupMode=null
        if(uri==null)pass.fill('\u0000') else work {
            try {
                val added=withContext(Dispatchers.IO){
                    val bytes=context.contentResolver.openInputStream(uri)?.use{input ->
                        val out=ByteArrayOutputStream();val buffer=ByteArray(8192);var n=input.read(buffer)
                        while(n!=-1){if(out.size()+n>BackupCrypto.MAX_BYTES)error("Backup exceeds limit");out.write(buffer,0,n);n=input.read(buffer)};out.toByteArray()
                    }?:error("Input unavailable")
                    store.restore(bytes,pass)
                }
                snack.showSnackbar(tr(ar,"أُضيفت سجلات: ","Imported new records: ")+added)
            } finally {pass.fill('\u0000')}
        }
    }
    val font=FontFamily(Font(R.font.noto_sans_arabic))
    val defaultType=Typography()
    val typography=defaultType.copy(
        displayLarge=defaultType.displayLarge.copy(fontFamily=font), displayMedium=defaultType.displayMedium.copy(fontFamily=font), displaySmall=defaultType.displaySmall.copy(fontFamily=font),
        headlineLarge=defaultType.headlineLarge.copy(fontFamily=font), headlineMedium=defaultType.headlineMedium.copy(fontFamily=font), headlineSmall=defaultType.headlineSmall.copy(fontFamily=font),
        titleLarge=defaultType.titleLarge.copy(fontFamily=font),titleMedium=defaultType.titleMedium.copy(fontFamily=font),titleSmall=defaultType.titleSmall.copy(fontFamily=font),
        bodyLarge=defaultType.bodyLarge.copy(fontFamily=font),bodyMedium=defaultType.bodyMedium.copy(fontFamily=font),bodySmall=defaultType.bodySmall.copy(fontFamily=font),
        labelLarge=defaultType.labelLarge.copy(fontFamily=font),labelMedium=defaultType.labelMedium.copy(fontFamily=font),labelSmall=defaultType.labelSmall.copy(fontFamily=font))
    val visibleEntries=remember(entries,query,section) {Domain.search(entries,query,section)}
    val visibleStarter=remember(starter,query,section) {StarterCatalog.search(starter,query,section)}
    MaterialTheme(colorScheme=if(dark)darkColors else lightColors,typography=typography) {
        CompositionLocalProvider(LocalLayoutDirection provides if(ar)LayoutDirection.Rtl else LayoutDirection.Ltr) {
            Scaffold(
                snackbarHost={SnackbarHost(snack)},
                bottomBar={
                    NavigationBar(containerColor=MaterialTheme.colorScheme.surface) {
                        NavigationBarItem(selected=!settings&&section==null,onClick={settings=false;selectedSection=null;query=""},icon={Text("⌂",fontSize=24.sp)},label={Text(tr(ar,"الرئيسية","Home"))})
                        NavigationBarItem(selected=!settings&&section==Section.BASIRA,onClick={settings=false;selectedSection=Section.BASIRA.name;query=""},icon={Text("▥",fontSize=24.sp)},label={Text(tr(ar,"بصيرة","Basira"))})
                        NavigationBarItem(selected=settings,onClick={settings=true;query=""},icon={Text("⚙",fontSize=24.sp)},label={Text(tr(ar,"الإعدادات","Settings"))})
                    }
                },
                floatingActionButton={
                    if(!settings&&section!=null&&ready&&!busy) FloatingActionButton(onClick={editing=null;scanValue="";creating=true}) {Text("+",fontSize=28.sp)}
                }
            ){padding ->
                LazyColumn(Modifier.fillMaxSize().padding(padding).background(MaterialTheme.colorScheme.background),contentPadding=PaddingValues(16.dp),verticalArrangement=Arrangement.spacedBy(12.dp)) {
                    item { Header(ar,if(settings)tr(ar,"الإعدادات","Settings")else section?.let{sectionName(it,ar)}?:tr(ar,"مدار 2030","MADAR 2030")) }
                    if(busy)item{LinearProgressIndicator(Modifier.fillMaxWidth())}
                    if(settings) {
                        item { SettingLine(tr(ar,"العربية","Arabic"),ar){ar=it;prefs.edit().putBoolean("arabic",it).apply()} }
                        item { SettingLine(tr(ar,"المظهر الليلي","Dark appearance"),dark){dark=it;prefs.edit().putBoolean("dark",it).apply()} }
                        item { Text(tr(ar,"البيانات والنسخ الاحتياطي","Data and backups"),style=MaterialTheme.typography.titleMedium) }
                        item { OutlinedButton(enabled=ready&&!busy,onClick={password="";backupMode="export"},modifier=Modifier.fillMaxWidth()){Text(tr(ar,"حفظ نسخة احتياطية مشفرة","Export encrypted backup"))} }
                        item { OutlinedButton(enabled=!busy,onClick={password="";backupMode="import"},modifier=Modifier.fillMaxWidth()){Text(tr(ar,"استعادة - إضافة السجلات الناقصة فقط","Restore missing records only"))} }
                        item { OutlinedButton(enabled=ready&&!busy,onClick={pdfConfirm=true},modifier=Modifier.fillMaxWidth()){Text(tr(ar,"تصدير ملخص PDF","Export PDF summary"))} }
                        item { Text(tr(ar,"مكتبة مدار المرفقة منفصلة عن سجلاتك. النسخ الاحتياطية تخص سجلاتك فقط، ولا توجد بعد قواعد منتجات أو نماذج ذكاء اصطناعي مرخّصة في هذا الإصدار.","The bundled library is separate from your records. Backups include private records only; licensed product databases and AI models are not yet enabled.")) }
                    } else {
                        if(!ready&&!busy)item {Text(notice,color=MaterialTheme.colorScheme.error);Button(onClick={refresh()}){Text(tr(ar,"أعد المحاولة","Retry"))}}
                        if(starterLoading)item {LinearProgressIndicator(Modifier.fillMaxWidth())}
                        if(starterError)item {Text(tr(ar,"تعذر فتح المحتوى المرفق؛ أعد المحاولة.","Unable to load bundled content; retry."),color=MaterialTheme.colorScheme.error);Button(onClick={starterRetry++}){Text(tr(ar,"أعد المحاولة","Retry"))}}
                        item { OutlinedTextField(query,{query=it.take(120)},label={Text(tr(ar,"بحث في المكتبة والسجلات","Search library and records"))},singleLine=true,modifier=Modifier.fillMaxWidth()) }
                        if(section==null&&query.isBlank()) {
                            item { Hero(ar,entries.size,starter.size,ready) }
                            items(Section.values().toList().chunked(2)){ row ->
                                Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.spacedBy(12.dp)){
                                    row.forEach{s->SectionTile(s,ar,Modifier.weight(1f)){selectedSection=s.name;query=""}}
                                    if(row.size==1)Spacer(Modifier.weight(1f))
                                }
                            }
                        } else {
                            if(section!=null) item {Text(subtitle(section,ar),color=MaterialTheme.colorScheme.onSurfaceVariant)}
                            if(section!=null&&query.isBlank()) item(key="offline-tools-"+section.name) {SectionOfflineTools(section,ar)}
                            if(section==Section.NAHDA&&query.isBlank()) item(key="recurrence") {
                                RecurrencePanel(ar,ready&&!busy,entries,
                                    { row->work { withContext(Dispatchers.IO){store.save(row)} } },
                                    { rows->work { val count=withContext(Dispatchers.IO){store.insertMissing(rows)}
                                        snack.showSnackbar(tr(ar,"أضيفت $count مهمة","Inserted $count tasks")) } })
                            }
                            if(section==Section.AMANAH&&query.isBlank()) item(key="finance-csv") {
                                FinanceCsvPanel(ar,ready&&!busy,{csvConfirm=true},{pickCsv.launch(arrayOf("text/csv","text/comma-separated-values","text/plain","application/octet-stream"))})
                            }
                            if(section==Section.IKTIFA&&query.isBlank()) item(key="grocy-preview") {
                                GrocySnapshotPanel(ar,ready&&!busy,grocyRows,{pickGrocy.launch(arrayOf("application/json","text/plain","application/octet-stream"))},{grocyRows=null})
                            }
                            if(section==Section.MADRASA&&query.isBlank()) item(key="math-drill") {MathDrill(ar)}
                            if(section==Section.LISAN&&query.isBlank()) item {
                                TranslationPanel(arabic=ar, enabled=ready&&!busy) { sourceText, translatedText, from, to ->
                                    val row = IntegrationRecords.translation(sourceText,translatedText,from,to)
                                    withContext(Dispatchers.IO){store.save(row)}
                                    entries=withContext(Dispatchers.IO){store.all()}
                                }
                                Text(tr(ar,"قاموس العبارات المرفق يعمل دون تنزيل؛ ابحث في المكتبة.","The bundled phrasebook works without downloads; search the library."))
                            }
                            if(section==Section.AMANAH) item {
                                val balances=Domain.balances(entries)
                                ElevatedCard(Modifier.fillMaxWidth()){
                                    Column(Modifier.padding(16.dp),verticalArrangement=Arrangement.spacedBy(5.dp)){
                                        Text(tr(ar,"الأرصدة حسب العملة","Balances by currency"),fontWeight=FontWeight.Bold)
                                        if(balances.isEmpty())Text(tr(ar,"لا توجد حركات مسجلة","No transactions recorded"))
                                        balances.forEach{(currency,total)->Text("$currency  ${total.toPlainString()}",fontSize=21.sp)}
                                        Text(tr(ar,"المعاملات","Transactions"),fontWeight=FontWeight.Bold)
                                        Row(horizontalArrangement=Arrangement.spacedBy(6.dp)){
                                            FilterChip(financeFilter=="all",{financeFilter="all"},{Text(tr(ar,"الكل","All"))})
                                            FilterChip(financeFilter=="income",{financeFilter="income"},{Text(tr(ar,"دخل","Income"))})
                                            FilterChip(financeFilter=="expense",{financeFilter="expense"},{Text(tr(ar,"مصروف","Expense"))})
                                        }
                                    }
                                }
                            }
                            if(section==Section.BASIRA)item {
                                Text(tr(ar,"سجلات بصيرة خاصة بالجهاز. البحث الخارجي منفصل وبموافقتك؛ حالة المقاطعة والسلامة الصحية غير معروفة دون دليل ومراجعة.","Basira private records stay on device. External lookup is separate and opt-in; boycott and health suitability remain unknown without verified evidence."))
                                OutlinedButton(enabled=ready&&!busy&&!productBusy,onClick={pickPhoto.launch("image/*")},modifier=Modifier.fillMaxWidth()){Text(tr(ar,"قراءة باركود أو QR من صورة","Read barcode or QR from image"))}
                                ProductLookupPanel(ar,productCode,{productCode=it.take(14);productResult=null},productBusy,productResult,
                                    canSave=ready&&!busy,
                                    onSave={ p ->
                                        work {
                                            val row = IntegrationRecords.product(p)
                                            val added = withContext(Dispatchers.IO){
                                                synchronized(store) {
                                                    if(IntegrationRecords.hasProduct(store.all(),row.value)) false
                                                    else {store.save(row);true}
                                                }
                                            }
                                            if(!added) snack.showSnackbar(tr(ar,"المنتج موجود في سجلاتك؛ لم نستبدله.","Product already saved; no record replaced."))
                                            else snack.showSnackbar(tr(ar,"حُفظ المنتج محليًا","Product saved locally"))
                                        }
                                    }){
                                    try {productConsent=ProductLookup.normalize(productCode)}
                                    catch(_:IllegalArgumentException){scope.launch{snack.showSnackbar(tr(ar,"أدخل باركود GTIN صحيحًا.","Enter a valid GTIN barcode."))}}
                                }
                            }
                            if(visibleStarter.isNotEmpty()) {
                                item {Text(tr(ar,"مكتبة مدار • محتوى جاهز للعمل دون إنترنت","MADAR library • bundled offline content"),style=MaterialTheme.typography.titleMedium,fontWeight=FontWeight.Bold)}
                                items(visibleStarter,key={"starter:"+it.section.name+":"+it.id}){card -> StarterCardView(card,ar)}
                            }
                            if(query.isNotBlank()&&visibleStarter.isEmpty()&&!starterLoading&&!starterError)item{Text(tr(ar,"لا توجد نتائج مطابقة في المكتبة.","No matching library content."))}
                            if(ready)item{Text(tr(ar,"سجلاتي الخاصة","My private records"),style=MaterialTheme.typography.titleMedium,fontWeight=FontWeight.Bold)}
                            val visible=if(!ready) emptyList() else if(section==Section.AMANAH) {
                                IntegrationRecords.finance(visibleEntries,financeFilter)
                            } else visibleEntries
                            if(ready&&visible.isEmpty()&&!busy)item{Text(tr(ar,if(query.isBlank())"لم تُنشئ سجلات شخصية بعد. أضف سجلًا من زر + داخل القسم." else "لا توجد سجلات شخصية مطابقة.",if(query.isBlank())"No private records yet. Use + within a section to create one." else "No matching private records."))}
                            items(visible,key={it.id}){entry ->
                                RecordCard(entry,ar,enabled=!busy,onEdit={editing=entry;creating=true;scanValue=""},onDelete={deleting=entry},onToggle={
                                    work{withContext(Dispatchers.IO){store.save(Entry(entry.id,entry.section,entry.title,entry.detail,entry.value,entry.tag,if(entry.state==EntryState.OPEN)EntryState.DONE else EntryState.OPEN,System.currentTimeMillis()))}}
                                })
                            }
                        }
                    }
                }
            }
            qrText?.let { payload ->
                AlertDialog(onDismissRequest={qrText=null},title={Text(tr(ar,"محتوى QR المحلي","Local QR content"))},
                    text={Column { Text(tr(ar,"لم يُفتح أي رابط ولم تُرسل البيانات.","No link was opened and no data was sent.")); SelectionContainer { Text(payload, maxLines=12) } }},
                    confirmButton={TextButton(onClick={qrText=null}){Text(tr(ar,"إغلاق","Close"))}})
            }
            productConsent?.let { code ->
                AlertDialog(onDismissRequest={productConsent=null},title={Text(tr(ar,"بحث عبر Open Food Facts؟","Search Open Food Facts online?"))},
                    text={Text(tr(ar,"سيُرسل رمز المنتج فقط إلى خدمة خارجية؛ قد ترى عنوان اتصالك بالإنترنت. لا تُرسل صور أو سجلات خاصة ولا تُحفظ النتيجة إلا بطلبك.","Only the product code is sent to an external service, which may see your IP address. No photos or private records are sent, and the result is saved only at your request."))},
                    confirmButton={TextButton(onClick={
                        productConsent=null;productBusy=true;productResult=null
                        scope.launch {
                            try {productResult=withContext(Dispatchers.IO){ProductLookup.find(code)}}
                            catch(e:CancellationException){throw e}
                            catch(_:Exception){productResult=ProductLookup.Result.Unavailable}
                            finally{productBusy=false}
                        }
                    }){Text(tr(ar,"أوافق وأبحث","Agree and search"))}},
                    dismissButton={TextButton(onClick={productConsent=null}){Text(tr(ar,"إلغاء","Cancel"))}})
            }
            if(creating) {
                val target=editing?.section?:section?:Section.BASIRA
                EntryEditor(target,editing,ar,scanValue,enabled=!busy,onDismiss={if(!busy){creating=false;editing=null}},onSave={row->
                    work{withContext(Dispatchers.IO){store.save(row)};creating=false;editing=null;scanValue=""}
                })
            }
            deleting?.let{entry ->
                AlertDialog(onDismissRequest={deleting=null},title={Text(tr(ar,"حذف السجل؟","Delete record?"))},text={Text(entry.title)},confirmButton={TextButton(onClick={deleting=null;work{withContext(Dispatchers.IO){store.delete(entry.id)}}}){Text(tr(ar,"حذف","Delete"))}},dismissButton={TextButton(onClick={deleting=null}){Text(tr(ar,"إلغاء","Cancel"))}})
            }
            if(csvConfirm) AlertDialog(onDismissRequest={csvConfirm=false}, title={Text(tr(ar,"تصدير غير مشفر","Unencrypted export"))},
                text={Text(tr(ar,"يمكن قراءة بياناتك المالية خارج مدار. هل تريد المتابعة؟","Your financial data can be read outside MADAR. Continue?"))},
                confirmButton={TextButton(onClick={csvConfirm=false;createCsv.launch("madar-finance.csv")}){Text(tr(ar,"متابعة","Continue"))}},
                dismissButton={TextButton(onClick={csvConfirm=false}){Text(tr(ar,"إلغاء","Cancel"))}})
            csvImport?.let { rows -> AlertDialog(onDismissRequest={csvImport=null},title={Text(tr(ar,"معاينة الاستيراد","Import preview"))},
                text={Text(tr(ar,"عدد المعاملات: ${rows.size}. ستُضاف المعاملات الجديدة فقط دون تعديل الموجودة.","Transactions: ${rows.size}. Only new IDs will be inserted; existing records remain unchanged."))},
                confirmButton={TextButton(enabled=ready&&!busy,onClick={csvImport=null;work {
                    val count=withContext(Dispatchers.IO){store.insertMissing(rows)}
                    snack.showSnackbar(tr(ar,"أضيفت $count معاملة","Inserted $count transactions"))
                }}){Text(tr(ar,"استيراد","Import"))}},
                dismissButton={TextButton(onClick={csvImport=null}){Text(tr(ar,"إلغاء","Cancel"))}}) }
            if(pdfConfirm)AlertDialog(onDismissRequest={pdfConfirm=false},title={Text(tr(ar,"تصدير ملخص غير مشفر؟","Export unencrypted summary?"))},text={Text(tr(ar,"يتضمن أعداد السجلات والأرصدة. اختر مكانًا آمنًا للحفظ.","Includes record counts and balances. Choose a safe location."))},confirmButton={TextButton(onClick={pdfConfirm=false;createPdf.launch("MADAR-summary.pdf")}){Text(tr(ar,"تصدير","Export"))}},dismissButton={TextButton(onClick={pdfConfirm=false}){Text(tr(ar,"إلغاء","Cancel"))}})
            backupMode?.let{mode->
                AlertDialog(onDismissRequest={password="";backupMode=null},title={Text(tr(ar,"كلمة مرور النسخة","Backup password"))},text={
                    Column {
                        Text(tr(ar,"10 أحرف على الأقل. لا يمكن استعادة كلمة المرور المفقودة.","At least 10 characters. A lost password cannot be recovered."))
                        OutlinedTextField(password,{password=it.take(256)},singleLine=true,visualTransformation=PasswordVisualTransformation(),keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.Password))
                    }
                },confirmButton={TextButton(enabled=password.length>=10,onClick={
                    // Close the dialog before launching the system picker. Callback owns the password.
                    backupMode=null
                    if(mode=="export")createBackup.launch("MADAR-backup.mdr")else openBackup.launch(arrayOf("application/octet-stream","*/*"))
                }){Text(tr(ar,"متابعة","Continue"))}},dismissButton={TextButton(onClick={password="";backupMode=null}){Text(tr(ar,"إلغاء","Cancel"))}})
            }
        }
    }
}

@Composable private fun Header(ar:Boolean,title:String) {
    Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically,horizontalArrangement=Arrangement.spacedBy(10.dp)){
        OrbitSymbol(Modifier.size(42.dp))
        Column {Text("MADAR OS",fontWeight=FontWeight.Bold,color=MaterialTheme.colorScheme.primary,letterSpacing=2.sp);Text(title,style=MaterialTheme.typography.titleLarge)}
    }
}
@Composable private fun OrbitSymbol(modifier:Modifier) {
    val color=MaterialTheme.colorScheme.primary
    Canvas(modifier){val r=size.minDimension/2;drawCircle(color,r*.70f,style=Stroke(width=2.dp.toPx()));drawLine(color,Offset(size.width*.1f,size.height*.8f),Offset(size.width*.9f,size.height*.2f),strokeWidth=2.dp.toPx(),cap=StrokeCap.Round);drawCircle(color,r*.16f,center=Offset(size.width*.84f,size.height*.25f))}
}
@Composable private fun Hero(ar:Boolean,count:Int,starterCount:Int,personalReady:Boolean) {
    val color=MaterialTheme.colorScheme.primary
    Card(shape=RoundedCornerShape(24.dp),modifier=Modifier.fillMaxWidth()){
        Column(Modifier.fillMaxWidth().background(Brush.linearGradient(listOf(MaterialTheme.colorScheme.surface,MaterialTheme.colorScheme.surfaceVariant))).padding(22.dp),verticalArrangement=Arrangement.spacedBy(8.dp)){
            Text(tr(ar,"عالمك الرقمي في مكان واحد","Your digital world in one place"),style=MaterialTheme.typography.headlineSmall,fontWeight=FontWeight.Bold)
            Text(tr(ar,"مساحة خاصة تعمل دون اتصال","Your private offline workspace"),color=color)
            Text(tr(ar,"مكتبة مدار الجاهزة: ","Bundled MADAR library: ")+starterCount)
            if(personalReady)Text(tr(ar,"سجلاتك الخاصة: ","Your private records: ")+count)
            else Text(tr(ar,"السجلات الشخصية غير متاحة حاليًا","Private records currently unavailable"))
        }
    }
}
@Composable private fun SectionTile(section:Section,ar:Boolean,modifier:Modifier,onClick:()->Unit) {
    val label=labels.getValue(section)
    val accent=Color(label.color)
    Card(onClick=onClick,modifier=modifier.heightIn(min=112.dp),shape=RoundedCornerShape(20.dp)){
        Column(Modifier.fillMaxWidth().padding(16.dp),verticalArrangement=Arrangement.spacedBy(7.dp)){
            Icon(painterResource(sectionIcons.getValue(section)),contentDescription=null,modifier=Modifier.size(30.dp),tint=if(MaterialTheme.colorScheme.background==darkColors.background)accent else MaterialTheme.colorScheme.primary)
            Text(sectionName(section,ar),style=MaterialTheme.typography.titleMedium,fontWeight=FontWeight.SemiBold)
            Text(subtitle(section,ar),style=MaterialTheme.typography.bodySmall,color=MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
@Composable private fun ProductLookupPanel(ar:Boolean,code:String,onChange:(String)->Unit,busy:Boolean,result:ProductLookup.Result?,canSave:Boolean,onSave:(ProductLookup.Product)->Unit,onSearch:()->Unit){
    ElevatedCard(Modifier.fillMaxWidth()){
        Column(Modifier.padding(16.dp),verticalArrangement=Arrangement.spacedBy(8.dp)){
            Text(tr(ar,"البحث عن منتج عبر الإنترنت","Online product lookup"),style=MaterialTheme.typography.titleMedium,fontWeight=FontWeight.Bold)
            Text(tr(ar,"قاعدة غذائية مجتمعية؛ قد لا تتوفر بعض منتجات اليمن. لا تقدم حكمًا طبيًا أو تصنيف مقاطعة.","Community food database; some Yemeni products may be missing. No medical or boycott judgment."))
            OutlinedTextField(code,onChange,enabled=!busy,singleLine=true,label={Text(tr(ar,"رقم الباركود","Barcode"))},keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.Number),modifier=Modifier.fillMaxWidth())
            Button(onClick=onSearch,enabled=!busy&&code.isNotBlank(),modifier=Modifier.fillMaxWidth()){Text(tr(ar,"بحث بعد الموافقة","Search with consent"))}
            if(busy)LinearProgressIndicator(Modifier.fillMaxWidth())
            when(result){
                is ProductLookup.Result.Found->{
                    val p=result.product
                    Text(p.name.ifBlank{tr(ar,"اسم المنتج غير متاح","Product name unavailable")},fontWeight=FontWeight.Bold)
                    Text(tr(ar,"العلامة: ","Brand: ")+p.brands.ifBlank{tr(ar,"غير معروفة","Unknown")})
                    Text(tr(ar,"الكمية: ","Quantity: ")+p.quantity.ifBlank{tr(ar,"غير معروفة","Unknown")})
                    p.modified?.let {Text(tr(ar,"تحديث المصدر: ","Source updated: ")+java.text.DateFormat.getDateInstance().format(java.util.Date(it*1000)))}
                    Text(tr(ar,"الباركود: ","Barcode: ")+p.code)
                    Text("Open Food Facts • ODbL / DbCL",style=MaterialTheme.typography.labelMedium)
                    SelectionContainer {Text("https://world.openfoodfacts.org/product/"+p.code,style=MaterialTheme.typography.bodySmall)}
                    OutlinedButton(enabled=canSave&&!busy,onClick={onSave(p)},modifier=Modifier.fillMaxWidth()){
                        Text(tr(ar,"حفظ المنتج لهذا الجهاز","Save product on this device"))
                    }
                }
                ProductLookup.Result.NotFound->Text(tr(ar,"لم يُعثر على المنتج في المصدر. حالته غير معروفة.","Product not found in this source. Its status is unknown."))
                ProductLookup.Result.RateLimited->Text(tr(ar,"الطلب مؤجل بسبب حد الخدمة؛ حاول لاحقًا.","Request limited by the service; try later."))
                ProductLookup.Result.Unavailable->Text(tr(ar,"تعذر الوصول إلى المصدر؛ جرّب لاحقًا أو استخدم السجل المحلي.","Source unavailable; try later or use a local record."))
                null->Unit
            }
        }
    }
}
@Composable private fun StarterCardView(card:StarterCatalog.Card,ar:Boolean){
    var expanded by remember(card.section,card.id){mutableStateOf(false)}
    ElevatedCard(modifier=Modifier.fillMaxWidth(),onClick={expanded=!expanded}){
        Column(Modifier.padding(16.dp),verticalArrangement=Arrangement.spacedBy(6.dp)){
            Text(sectionName(card.section,ar)+" • "+when(card.kind){
                "FLASHCARD"->tr(ar,"بطاقة مراجعة","Flashcard")
                "CHECKLIST"->tr(ar,"قائمة إرشادية","Checklist")
                else->tr(ar,"دليل عملي","Guide")
            },style=MaterialTheme.typography.labelMedium,color=MaterialTheme.colorScheme.primary)
            Text(card.title(ar),style=MaterialTheme.typography.titleMedium,fontWeight=FontWeight.SemiBold)
            AnimatedVisibility(expanded){Text(card.body(ar),style=MaterialTheme.typography.bodyMedium)}
            Text(if(expanded)tr(ar,"إخفاء","Hide")else if(card.kind=="FLASHCARD")tr(ar,"إظهار الإجابة","Reveal answer")else tr(ar,"قراءة المزيد","Read more"),color=MaterialTheme.colorScheme.primary,style=MaterialTheme.typography.labelMedium)
        }
    }
}
@Composable private fun SettingLine(label:String,checked:Boolean,onChange:(Boolean)->Unit){
    Row(Modifier.fillMaxWidth(),verticalAlignment=Alignment.CenterVertically){
        Text(label,Modifier.weight(1f));Switch(checked,onChange)
    }
}
@Composable private fun RecordCard(entry:Entry,ar:Boolean,enabled:Boolean,onEdit:()->Unit,onDelete:()->Unit,onToggle:()->Unit) {
    var expanded by remember(entry.id){mutableStateOf(false)}
    val color by animateColorAsState(if(expanded)MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.surface,tween(220),label="record")
    Card(onClick={expanded=!expanded},modifier=Modifier.fillMaxWidth(),colors=CardDefaults.cardColors(containerColor=color)){
        Column(Modifier.padding(16.dp),verticalArrangement=Arrangement.spacedBy(6.dp)){
            Text(entry.title,style=MaterialTheme.typography.titleMedium,fontWeight=FontWeight.SemiBold)
            Text(sectionName(entry.section,ar),style=MaterialTheme.typography.labelSmall,color=MaterialTheme.colorScheme.onSurfaceVariant)
            val hideAnswer=entry.section==Section.MADRASA||entry.section==Section.LISAN
            if(entry.value.isNotEmpty()&&!hideAnswer)Text(entry.value+(if(entry.section==Section.AMANAH)" "+entry.tag else ""))
            if(entry.section==Section.AMANAH)Text(if(entry.state==EntryState.INCOME)tr(ar,"دخل","Income")else tr(ar,"مصروف","Expense"))
            else if(entry.state==EntryState.DONE)Text(tr(ar,"مكتمل","Done"),color=MaterialTheme.colorScheme.primary)
            AnimatedVisibility(expanded){
                Column(verticalArrangement=Arrangement.spacedBy(4.dp)){
                    if(entry.detail.isNotEmpty())Text(entry.detail)
                    if(hideAnswer&&entry.value.isNotEmpty())Text(entry.value,fontWeight=FontWeight.Bold)
                    if(entry.tag.isNotEmpty()&&entry.section!=Section.AMANAH)Text(entry.tag)
                    Row(horizontalArrangement=Arrangement.spacedBy(4.dp)){
                        TextButton(enabled=enabled,onClick=onEdit){Text(tr(ar,"تعديل","Edit"))}
                        TextButton(enabled=enabled,onClick=onDelete){Text(tr(ar,"حذف","Delete"))}
                        if(entry.section!=Section.AMANAH)TextButton(enabled=enabled,onClick=onToggle){Text(if(entry.state==EntryState.OPEN)tr(ar,"تم","Done")else tr(ar,"إعادة فتح","Reopen"))}
                    }
                }
            }
        }
    }
}
@Composable private fun EntryEditor(section:Section,entry:Entry?,ar:Boolean,scanValue:String,enabled:Boolean,onDismiss:()->Unit,onSave:(Entry)->Unit) {
    var title by remember { mutableStateOf(entry?.title?:"") }
    var detail by remember { mutableStateOf(entry?.detail?:"") }
    var value by remember { mutableStateOf(entry?.value?:scanValue) }
    var tag by remember { mutableStateOf(entry?.tag?:if(section==Section.AMANAH)"YER" else "") }
    var state by remember { mutableStateOf(entry?.state?:if(section==Section.AMANAH)EntryState.EXPENSE else EntryState.OPEN) }
    var error by remember { mutableStateOf(false) }
    AlertDialog(onDismissRequest=onDismiss,title={Text(sectionName(section,ar))},text={
        LazyColumn(verticalArrangement=Arrangement.spacedBy(8.dp),modifier=Modifier.heightIn(max=440.dp)){
            item{OutlinedTextField(title,{title=it.take(Domain.MAX_TITLE)},label={Text(tr(ar,"العنوان","Title"))},modifier=Modifier.fillMaxWidth())}
            item{OutlinedTextField(detail,{detail=it.take(Domain.MAX_DETAIL)},label={Text(tr(ar,"التفاصيل","Details"))},modifier=Modifier.fillMaxWidth())}
            item{OutlinedTextField(value,{value=it.take(Domain.MAX_VALUE)},label={Text(valueLabel(section,ar))},modifier=Modifier.fillMaxWidth(),singleLine=true)}
            if(section==Section.AMANAH){
                item {Row(horizontalArrangement=Arrangement.spacedBy(4.dp)){listOf("YER","USD","SAR").forEach{c->FilterChip(selected=tag==c,onClick={tag=c},label={Text(c)})}}}
                item {Row(horizontalArrangement=Arrangement.spacedBy(4.dp)){FilterChip(selected=state==EntryState.INCOME,onClick={state=EntryState.INCOME},label={Text(tr(ar,"دخل","Income"))});FilterChip(selected=state==EntryState.EXPENSE,onClick={state=EntryState.EXPENSE},label={Text(tr(ar,"مصروف","Expense"))})}}
            } else item{OutlinedTextField(tag,{tag=it.take(Domain.MAX_TAG)},label={Text(tr(ar,"تصنيف / مرجع (اختياري)","Category / source (optional)"))},modifier=Modifier.fillMaxWidth())}
            if(error)item{Text(tr(ar,"تحقق من الحقول والمبلغ أو رمز الباركود.","Check the required fields, amount or barcode."),color=MaterialTheme.colorScheme.error)}
        }
    },confirmButton={TextButton(enabled=enabled,onClick={
        try {val row=if(entry==null)Entry.create(section,title,detail,value,tag,state)else Entry(entry.id,section,title,detail,value,tag,state,System.currentTimeMillis());onSave(row)}
        catch(_:IllegalArgumentException){error=true}
    }){Text(tr(ar,"حفظ","Save"))}},dismissButton={TextButton(enabled=enabled,onClick=onDismiss){Text(tr(ar,"إلغاء","Cancel"))}})
}
