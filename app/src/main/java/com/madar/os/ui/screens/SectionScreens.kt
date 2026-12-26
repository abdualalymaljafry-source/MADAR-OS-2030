package com.madar.os.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.madar.core.Domain
import com.madar.core.StarterCatalog
import com.madar.os.catalog.CardCatalogLoader
import com.madar.os.products.OpenFoodFactsClient
import kotlinx.coroutines.CancellationException
import androidx.compose.ui.unit.dp
import com.madar.os.data.*
import kotlinx.coroutines.launch

// ============ Amanah ============
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AmanahScreen(repo: AmanahRepository) {
    val wallets by repo.wallets().collectAsStateWithLifecycle(initialValue = emptyList())
    val scope = rememberCoroutineScope()
    var showDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = { TopAppBar(title = { Text("أمانة — المحافظ") }) },
        floatingActionButton = {
            FloatingActionButton(onClick = { showDialog = true }) {
                Icon(Icons.Default.Add, "إضافة")
            }
        }
    ) { pad ->
        LazyColumn(Modifier.padding(pad).padding(16.dp)) {
            items(wallets) { w ->
                ListItem(
                    headlineContent = { Text(w.name) },
                    supportingContent = { Text("${w.balance} ${w.currency}") },
                    trailingContent = {
                        IconButton(onClick = { scope.launch { repo.deleteWallet(w) } }) {
                            Icon(Icons.Default.Delete, "حذف")
                        }
                    }
                )
            }
        }
    }

    if (showDialog) {
        var name by remember { mutableStateOf("") }
        var currency by remember { mutableStateOf("YER") }
        var balance by remember { mutableStateOf("0") }
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("محفظة جديدة") },
            text = {
                Column {
                    OutlinedTextField(name, { name = it }, label = { Text("الاسم") })
                    OutlinedTextField(currency, { currency = it }, label = { Text("العملة") })
                    OutlinedTextField(balance, { balance = it }, label = { Text("الرصيد") })
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (name.isNotBlank()) {
                        scope.launch {
                            repo.addWallet(
                                Wallet(
                                    name = name,
                                    currency = currency,
                                    balance = balance.toDoubleOrNull() ?: 0.0
                                )
                            )
                        }
                        showDialog = false
                    }
                }) { Text("حفظ") }
            },
            dismissButton = { TextButton(onClick = { showDialog = false }) { Text("إلغاء") } }
        )
    }
}

// ============ Nahda ============
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NahdaScreen(repo: NahdaRepository) {
    val tasks by repo.tasks().collectAsStateWithLifecycle(initialValue = emptyList())
    val scope = rememberCoroutineScope()
    var showDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = { TopAppBar(title = { Text("نهضة — المهام") }) },
        floatingActionButton = {
            FloatingActionButton(onClick = { showDialog = true }) {
                Icon(Icons.Default.Add, "إضافة")
            }
        }
    ) { pad ->
        LazyColumn(Modifier.padding(pad).padding(16.dp)) {
            items(tasks) { t ->
                ListItem(
                    headlineContent = { Text(t.title) },
                    supportingContent = { Text(if (t.completed) "مكتملة" else "قيد التنفيذ") },
                    trailingContent = {
                        IconButton(onClick = { scope.launch { repo.deleteTask(t) } }) {
                            Icon(Icons.Default.Delete, "حذف")
                        }
                    }
                )
            }
        }
    }

    if (showDialog) {
        var title by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("مهمة جديدة") },
            text = { OutlinedTextField(title, { title = it }, label = { Text("العنوان") }) },
            confirmButton = {
                TextButton(onClick = {
                    if (title.isNotBlank()) {
                        scope.launch { repo.addTask(TaskItem(title = title)) }
                        showDialog = false
                    }
                }) { Text("حفظ") }
            },
            dismissButton = { TextButton(onClick = { showDialog = false }) { Text("إلغاء") } }
        )
    }
}

// ============ Lisan ============
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LisanScreen(repo: LisanRepository) {
    val history by repo.history().collectAsStateWithLifecycle(initialValue = emptyList())
    val scope = rememberCoroutineScope()
    var showDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = { TopAppBar(title = { Text("لسان الأمة") }) },
        floatingActionButton = {
            FloatingActionButton(onClick = { showDialog = true }) {
                Icon(Icons.Default.Add, "إضافة")
            }
        }
    ) { pad ->
        LazyColumn(Modifier.padding(pad).padding(16.dp)) {
            item {
                TranslationPanel(true) { src, tgt, from, to ->
                    repo.addHistory(TranslationHistory(sourceText=src, translatedText=tgt, sourceLang=from, targetLang=to))
                }
            }
            items(history) { h ->
                ListItem(
                    headlineContent = { Text(h.sourceText) },
                    supportingContent = { Text("→ ${h.translatedText}") }
                )
            }
        }
    }

    if (showDialog) {
        var src by remember { mutableStateOf("") }
        var tgt by remember { mutableStateOf("") }
        var from by remember { mutableStateOf("ar") }
        var to by remember { mutableStateOf("en") }
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("تدوين ترجمة يدوية") },
            text = {
                Column {
                    OutlinedTextField(src, { src = it }, label = { Text("النص") })
                    OutlinedTextField(tgt, { tgt = it }, label = { Text("الترجمة") })
                    OutlinedTextField(from, { from = it }, label = { Text("من") })
                    OutlinedTextField(to, { to = it }, label = { Text("إلى") })
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (src.isNotBlank()) {
                        scope.launch {
                            repo.addHistory(TranslationHistory(sourceText = src, translatedText = tgt, sourceLang = from, targetLang = to))
                        }
                        showDialog = false
                    }
                }) { Text("حفظ") }
            },
            dismissButton = { TextButton(onClick = { showDialog = false }) { Text("إلغاء") } }
        )
    }
}

// ============ Iktifa ============
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IktifaScreen(repo: IktifaRepository) {
    val inventoryItems by repo.inventory().collectAsStateWithLifecycle(initialValue = emptyList())
    val scope = rememberCoroutineScope()
    var showDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = { TopAppBar(title = { Text("اكتفاء — المخزون") }) },
        floatingActionButton = {
            FloatingActionButton(onClick = { showDialog = true }) {
                Icon(Icons.Default.Add, "إضافة")
            }
        }
    ) { pad ->
        LazyColumn(Modifier.padding(pad).padding(16.dp)) {
            items(inventoryItems) { i ->
                ListItem(
                    headlineContent = { Text(i.name) },
                    supportingContent = { Text("${i.quantity} ${i.unit}") },
                    trailingContent = {
                        IconButton(onClick = { scope.launch { repo.deleteItem(i) } }) {
                            Icon(Icons.Default.Delete, "حذف")
                        }
                    }
                )
            }
        }
    }

    if (showDialog) {
        var name by remember { mutableStateOf("") }
        var qty by remember { mutableStateOf("1") }
        var unit by remember { mutableStateOf("pcs") }
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("صنف جديد") },
            text = {
                Column {
                    OutlinedTextField(name, { name = it }, label = { Text("الاسم") })
                    OutlinedTextField(qty, { qty = it }, label = { Text("الكمية") })
                    OutlinedTextField(unit, { unit = it }, label = { Text("الوحدة") })
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (name.isNotBlank()) {
                        scope.launch {
                            repo.addItem(
                                InventoryItem(
                                    name = name,
                                    quantity = qty.toDoubleOrNull() ?: 0.0,
                                    unit = unit
                                )
                            )
                        }
                        showDialog = false
                    }
                }) { Text("حفظ") }
            },
            dismissButton = { TextButton(onClick = { showDialog = false }) { Text("إلغاء") } }
        )
    }
}

// ============ Madrasa ============
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MadrasaScreen(repo: MadrasaRepository) {
    val lessons by repo.lessons().collectAsStateWithLifecycle(initialValue = emptyList())
    val scope = rememberCoroutineScope()
    var showDialog by remember { mutableStateOf(false) }
    val ctx = LocalContext.current
    var cards by remember { mutableStateOf<List<StarterCatalog.Card>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var failed by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }
    LaunchedEffect(Unit) {
        try { cards = CardCatalogLoader.load(ctx.applicationContext) }
        catch (e: CancellationException) { throw e }
        catch (_: Exception) { failed = true }
        finally { loading = false }
    }
    val filtered = remember(cards, query) { StarterCatalog.search(cards, query, Domain.Section.MADRASA) }

    Scaffold(
        topBar = { TopAppBar(title = { Text("مدرسة") }) },
        floatingActionButton = {
            FloatingActionButton(onClick = { showDialog = true }) {
                Icon(Icons.Default.Add, "إضافة")
            }
        }
    ) { pad ->
        LazyColumn(Modifier.padding(pad).padding(16.dp)) {
            item {
                Text("دروس المكتبة المرفقة • إجمالي المكتبة: ${cards.size}",style=MaterialTheme.typography.titleMedium)
                OutlinedTextField(query,{query=it.take(120)},label={Text("بحث في بطاقات مدرسة")},modifier=Modifier.fillMaxWidth())
                if (loading) LinearProgressIndicator(Modifier.fillMaxWidth())
                if (failed) Text("تعذر فتح الكتالوج المرفق",color=MaterialTheme.colorScheme.error)
            }
            items(filtered,key={"catalog:"+it.id}) { card ->
                var expanded by remember(card.id) { mutableStateOf(false) }
                Card(onClick={expanded=!expanded},modifier=Modifier.fillMaxWidth().padding(vertical=3.dp)) {
                    Column(Modifier.padding(12.dp)){
                        Text(card.titleAr,style=MaterialTheme.typography.titleMedium)
                        if(expanded) Text(card.bodyAr)
                    }
                }
            }
            item { Text("دروسي الخاصة",style=MaterialTheme.typography.titleMedium) }
            items(lessons) { l ->
                ListItem(
                    headlineContent = { Text(l.title) },
                    supportingContent = { Text("${l.subject} — ${l.level}") },
                    trailingContent = {
                        IconButton(onClick = { scope.launch { repo.deleteLesson(l) } }) {
                            Icon(Icons.Default.Delete, "حذف")
                        }
                    }
                )
            }
        }
    }

    if (showDialog) {
        var title by remember { mutableStateOf("") }
        var subject by remember { mutableStateOf("") }
        var level by remember { mutableStateOf("") }
        var content by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("درس جديد") },
            text = {
                Column {
                    OutlinedTextField(title, { title = it }, label = { Text("العنوان") })
                    OutlinedTextField(subject, { subject = it }, label = { Text("المادة") })
                    OutlinedTextField(level, { level = it }, label = { Text("المستوى") })
                    OutlinedTextField(content, { content = it }, label = { Text("المحتوى") })
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (title.isNotBlank()) {
                        scope.launch {
                            repo.addLesson(
                                Lesson(
                                    title = title,
                                    subject = subject,
                                    level = level,
                                    content = content
                                )
                            )
                        }
                        showDialog = false
                    }
                }) { Text("حفظ") }
            },
            dismissButton = { TextButton(onClick = { showDialog = false }) { Text("إلغاء") } }
        )
    }
}

// ============ Aql ============
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AqlScreen(repo: AqlRepository) {
    val articles by repo.articles().collectAsStateWithLifecycle(initialValue = emptyList())
    val scope = rememberCoroutineScope()
    var showDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = { TopAppBar(title = { Text("عقل الأمة") }) },
        floatingActionButton = {
            FloatingActionButton(onClick = { showDialog = true }) {
                Icon(Icons.Default.Add, "إضافة")
            }
        }
    ) { pad ->
        LazyColumn(Modifier.padding(pad).padding(16.dp)) {
            items(articles) { a ->
                ListItem(
                    headlineContent = { Text(a.title) },
                    supportingContent = { Text(a.category) },
                    trailingContent = {
                        IconButton(onClick = { scope.launch { repo.deleteArticle(a) } }) {
                            Icon(Icons.Default.Delete, "حذف")
                        }
                    }
                )
            }
        }
    }

    if (showDialog) {
        var title by remember { mutableStateOf("") }
        var content by remember { mutableStateOf("") }
        var category by remember { mutableStateOf("") }
        var source by remember { mutableStateOf("") }
        var license by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("مقال جديد") },
            text = {
                Column {
                    OutlinedTextField(title, { title = it }, label = { Text("العنوان") })
                    OutlinedTextField(content, { content = it }, label = { Text("المحتوى") })
                    OutlinedTextField(category, { category = it }, label = { Text("التصنيف") })
                    OutlinedTextField(source, { source = it }, label = { Text("المصدر") })
                    OutlinedTextField(license, { license = it }, label = { Text("الترخيص") })
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (title.isNotBlank()) {
                        scope.launch {
                            repo.addArticle(
                                Article(
                                    title = title,
                                    content = content,
                                    category = category,
                                    sourceUrl = source,
                                    license = license
                                )
                            )
                        }
                        showDialog = false
                    }
                }) { Text("حفظ") }
            },
            dismissButton = { TextButton(onClick = { showDialog = false }) { Text("إلغاء") } }
        )
    }
}

// ============ Waqf ============
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WaqfScreen(repo: WaqfRepository) {
    val initiatives by repo.initiatives().collectAsStateWithLifecycle(initialValue = emptyList())
    val scope = rememberCoroutineScope()
    var showDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = { TopAppBar(title = { Text("وقف المستقبل") }) },
        floatingActionButton = {
            FloatingActionButton(onClick = { showDialog = true }) {
                Icon(Icons.Default.Add, "إضافة")
            }
        }
    ) { pad ->
        LazyColumn(Modifier.padding(pad).padding(16.dp)) {
            items(initiatives) { i ->
                ListItem(
                    headlineContent = { Text(i.name) },
                    supportingContent = { Text(i.status) },
                    trailingContent = {
                        IconButton(onClick = { scope.launch { repo.deleteInitiative(i) } }) {
                            Icon(Icons.Default.Delete, "حذف")
                        }
                    }
                )
            }
        }
    }

    if (showDialog) {
        var name by remember { mutableStateOf("") }
        var desc by remember { mutableStateOf("") }
        var goal by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("مبادرة جديدة") },
            text = {
                Column {
                    OutlinedTextField(name, { name = it }, label = { Text("الاسم") })
                    OutlinedTextField(desc, { desc = it }, label = { Text("الوصف") })
                    OutlinedTextField(goal, { goal = it }, label = { Text("الهدف") })
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (name.isNotBlank()) {
                        scope.launch {
                            repo.addInitiative(
                                Initiative(name = name, description = desc, goal = goal)
                            )
                        }
                        showDialog = false
                    }
                }) { Text("حفظ") }
            },
            dismissButton = { TextButton(onClick = { showDialog = false }) { Text("إلغاء") } }
        )
    }
}

// ============ Sadaqa ============
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SadaqaScreen(repo: SadaqaRepository) {
    val profiles by repo.profiles().collectAsStateWithLifecycle(initialValue = emptyList())
    val opportunities by repo.opportunities().collectAsStateWithLifecycle(initialValue = emptyList())
    val scope = rememberCoroutineScope()
    var tab by remember { mutableStateOf(0) }
    var showDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            Column {
                TopAppBar(title = { Text("صدقة مهارة") })
                TabRow(selectedTabIndex = tab) {
                    Tab(tab == 0, { tab = 0 }, text = { Text("الملفات") })
                    Tab(tab == 1, { tab = 1 }, text = { Text("الفرص") })
                }
            }
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showDialog = true }) {
                Icon(Icons.Default.Add, "إضافة")
            }
        }
    ) { pad ->
        LazyColumn(Modifier.padding(pad).padding(16.dp)) {
            if (tab == 0) {
                items(profiles) { p ->
                    ListItem(
                        headlineContent = { Text(p.name) },
                        supportingContent = { Text(p.skills) }
                    )
                }
            } else {
                items(opportunities) { o ->
                    ListItem(
                        headlineContent = { Text(o.title) },
                        supportingContent = { Text(o.neededSkills) }
                    )
                }
            }
        }
    }

    if (showDialog) {
        var title by remember { mutableStateOf("") }
        var detail by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text(if (tab == 0) "ملف مهاري" else "فرصة تطوع") },
            text = {
                Column {
                    OutlinedTextField(title, { title = it }, label = { Text("الاسم/العنوان") })
                    OutlinedTextField(detail, { detail = it }, label = { Text("المهارات/الوصف") })
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (title.isNotBlank()) {
                        scope.launch {
                            if (tab == 0) repo.addProfile(SkillProfile(name = title, skills = detail))
                            else repo.addOpportunity(Opportunity(title = title, neededSkills = detail))
                        }
                        showDialog = false
                    }
                }) { Text("حفظ") }
            },
            dismissButton = { TextButton(onClick = { showDialog = false }) { Text("إلغاء") } }
        )
    }
}

// ============ Basira ============
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BasiraScreen(repo: BasiraRepository) {
    val products by repo.products().collectAsStateWithLifecycle(initialValue = emptyList())
    val scans by repo.scans().collectAsStateWithLifecycle(initialValue = emptyList())
    val scope = rememberCoroutineScope()
    val client = remember { OpenFoodFactsClient() }
    var barcode by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var consent by remember { mutableStateOf<String?>(null) }
    var status by remember { mutableStateOf("") }

    Scaffold(
        topBar = { TopAppBar(title = { Text("بصيرة — المنتجات") }) }
    ) { pad ->
        LazyColumn(Modifier.padding(pad).padding(16.dp)) {
            item {
                Column(verticalArrangement=Arrangement.spacedBy(8.dp)){
                    OutlinedTextField(barcode,{barcode=it.take(14)},enabled=!busy,label={Text("الباركود")},modifier=Modifier.fillMaxWidth())
                    Button(enabled=!busy&&barcode.isNotBlank(),onClick={
                        val code=runCatching{com.madar.os.ProductLookup.normalize(barcode)}.getOrNull()
                        if(code==null) status="باركود غير صالح"
                        else {
                            busy=true; status=""
                            scope.launch {
                                try {
                                    val cached=repo.byBarcode(code)
                                    if(cached!=null) {repo.logScan(ScanHistory(barcode=code));status="المنتج محفوظ محليًا: "+cached.name}
                                    else consent=code
                                } catch(e:CancellationException){throw e}
                                catch(_:Exception){status="تعذر فتح ذاكرة المنتجات"}
                                finally{busy=false}
                            }
                        }
                    },modifier=Modifier.fillMaxWidth()){Text("البحث بالباركود")}
                    if(busy) LinearProgressIndicator(Modifier.fillMaxWidth())
                    if(status.isNotBlank())Text(status)
                }
            }
            item {
                Card(Modifier.fillMaxWidth().padding(8.dp)) {
                    Column(Modifier.padding(16.dp)) {
                        Text("آخر عمليات المسح", style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(8.dp))
                        if (scans.isEmpty()) {
                            Text("لا توجد عمليات مسح بعد")
                        } else {
                            scans.take(5).forEach { s ->
                                Text("• ${s.barcode}")
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "المصدر: Open Food Facts (ODbL 1.0)",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
            items(products) { p ->
                ListItem(
                    headlineContent = { Text(p.name.ifBlank { p.barcode }) },
                    supportingContent = { Text(listOf(p.brand,p.quantity,p.lastUpdated).filter{it.isNotBlank()}.joinToString(" • ")) },
                    overlineContent = { Text(p.source+" • "+p.license) }
                )
            }
        }
    }
    consent?.let { code ->
        AlertDialog(onDismissRequest={consent=null}, title={Text("بحث خارجي وحفظ محلي؟")},
            text={Text("سيُرسل الباركود فقط إلى Open Food Facts وقد يرى المصدر عنوان الاتصال. تُحفظ نتيجة البحث في سجل المنتجات المحلي بموافقتك؛ لا تُرسل الصور أو السجلات الشخصية.")},
            confirmButton={TextButton(onClick={
                consent=null;busy=true
                scope.launch {
                    try {
                        val result=client.fetch(code)
                        if(result==null) status="لم يُعثر على المنتج"
                        else {
                            repo.upsert(Product(barcode=result.barcode,name=result.name,brand=result.brand,
                                quantity=result.quantity,source="Open Food Facts",license="ODbL / DbCL",lastUpdated=result.lastUpdated))
                            repo.logScan(ScanHistory(barcode=result.barcode))
                            status="حُفظ المنتج مع مصدره"
                        }
                    } catch(e:CancellationException){throw e}
                    catch(_:Exception){status="تعذر البحث أو الحفظ؛ حاول لاحقًا"}
                    finally{busy=false}
                }
            }){Text("أوافق وأبحث")}},dismissButton={TextButton(onClick={consent=null}){Text("إلغاء")}})
    }

}
