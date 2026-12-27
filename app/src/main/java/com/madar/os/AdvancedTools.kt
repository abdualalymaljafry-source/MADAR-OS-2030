package com.madar.os

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.madar.core.Domain
import com.madar.os.advanced.RecurringTasks
import java.time.LocalDate

private fun label(ar:Boolean,a:String,e:String)=if(ar)a else e

@Composable
internal fun RecurrencePanel(ar:Boolean, enabled:Boolean, entries:List<Domain.Entry>,
    onCreate:(Domain.Entry)->Unit, onGenerate:(List<Domain.Entry>)->Unit) {
    var title by remember { mutableStateOf("") }
    var start by remember { mutableStateOf(LocalDate.now().toString()) }
    var interval by remember { mutableStateOf("1") }
    var frequency by remember { mutableStateOf("WEEKLY") }
    var preview by remember { mutableStateOf<Domain.Entry?>(null) }
    var dates by remember { mutableStateOf<List<Domain.Entry>>(emptyList()) }
    var generate by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf(false) }
    ElevatedCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement=Arrangement.spacedBy(8.dp)) {
            Text(label(ar,"المهام المتكررة","Recurring tasks"),style=MaterialTheme.typography.titleMedium)
            Text(label(ar,"احسب المواعيد دون اتصال (حتى 100 سلسلة نشطة دفعة واحدة). لا توجد تنبيهات تلقائية.","Calculate dates offline (up to 100 active series per batch). No automatic reminders."))
            OutlinedTextField(title,{ title=it.take(120) },label={Text(label(ar,"اسم المهمة","Task title"))},modifier=Modifier.fillMaxWidth(),singleLine=true)
            OutlinedTextField(start,{start=it.take(10)},label={Text("YYYY-MM-DD")},modifier=Modifier.fillMaxWidth(),singleLine=true)
            OutlinedTextField(interval,{interval=it.take(2)},label={Text(label(ar,"الفاصل (1–30)","Interval (1–30)"))},modifier=Modifier.fillMaxWidth(),singleLine=true)
            listOf("DAILY" to label(ar,"يومي","Daily"),"WEEKLY" to label(ar,"أسبوعي","Weekly"),
                "MONTHLY" to label(ar,"شهري","Monthly"),"YEARLY" to label(ar,"سنوي","Yearly")).chunked(2).forEach { pair ->
                Row(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
                    pair.forEach { (key,name) -> FilterChip(selected=frequency==key,onClick={frequency=key},label={Text(name)},modifier=Modifier.weight(1f)) }
                }
            }
            Button(enabled=enabled,onClick={
                try {
                    val series=RecurringTasks.series(title,Domain.digits(start),frequency,Domain.digits(interval).toInt())
                    dates=RecurringTasks.upcoming(series,LocalDate.now(),5)
                    preview=series; generate=false; error=false
                } catch(_:Exception){error=true}
            }) { Text(label(ar,"معاينة وحفظ التكرار","Preview and save series")) }
            if(error) Text(label(ar,"تحقق من التاريخ والفاصل والعنوان.","Check date, interval and title."),color=MaterialTheme.colorScheme.error)
            val series=entries.filter{it.section==Domain.Section.NAHDA&&it.tag==RecurringTasks.TAG&&it.state==Domain.State.OPEN}
            Text(label(ar,"السلاسل النشطة: ${series.size}","Active series: ${series.size}"))
            if(series.isNotEmpty()) {
                Button(enabled=enabled,onClick={
                    try {
                        require(series.size<=100)
                        val existing=entries.mapTo(HashSet()){it.id}
                        dates=series.flatMap{RecurringTasks.upcoming(it,LocalDate.now(),5)}
                            .filterNot{row->row.id in existing}
                        preview=null;generate=true;error=false
                    } catch(_:Exception){error=true}
                }) {Text(label(ar,"توليد 5 مواعيد قادمة لكل سلسلة","Generate next 5 dates per series"))}
            }
        }
    }
    if(preview!=null||generate) AlertDialog(onDismissRequest={preview=null;generate=false},title={Text(label(ar,"معاينة التكرار","Recurrence preview"))},
        text={Column {Text(label(ar,"عدد المهام الجديدة: ${dates.size}","New dates: ${dates.size}"));dates.take(10).forEach{Text("${it.value} · ${it.title}")};if(dates.size>10) Text(label(ar,"تظهر أول 10 مواعيد فقط","First 10 dates shown"))}},
        confirmButton={TextButton(enabled=enabled&&(preview!=null||dates.isNotEmpty()),onClick={
            val p=preview
            if(p!=null) onCreate(p) else onGenerate(dates)
            preview=null;generate=false
        }){Text(label(ar,"حفظ","Save"))}},
        dismissButton={TextButton(onClick={preview=null;generate=false}){Text(label(ar,"إلغاء","Cancel"))}})
}

@Composable
internal fun FinanceCsvPanel(ar:Boolean, enabled:Boolean, onExport:()->Unit,onImport:()->Unit) {
    ElevatedCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp),verticalArrangement=Arrangement.spacedBy(8.dp)) {
            Text(label(ar,"استيراد وتصدير المعاملات CSV","CSV transaction exchange"),style=MaterialTheme.typography.titleMedium)
            Text(label(ar,"صيغة نهضة المسلم المتوافقة مع مدار (حتى 1000 معاملة و2 ميغابايت). ملف CSV غير مشفر؛ استخدم النسخ المشفرة للبيانات الحساسة.","Nahdat Al-Muslim (MADAR-compatible) format (up to 1000 transactions and 2 MB). CSV is unencrypted; use encrypted backups for sensitive data."))
            OutlinedButton(enabled=enabled,onClick=onExport,modifier=Modifier.fillMaxWidth()){Text(label(ar,"تصدير CSV غير مشفر","Export unencrypted CSV"))}
            OutlinedButton(enabled=enabled,onClick=onImport,modifier=Modifier.fillMaxWidth()){Text(label(ar,"استيراد CSV — إضافة الناقص فقط","Import CSV — missing records only"))}
        }
    }
}

@Composable
internal fun GrocySnapshotPanel(ar:Boolean, enabled:Boolean, rows:List<com.madar.os.advanced.GrocyStock.Row>?,
    onPick:()->Unit,onClear:()->Unit) {
    var query by remember { mutableStateOf("") }
    var lowOnly by remember { mutableStateOf(false) }
    ElevatedCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp),verticalArrangement=Arrangement.spacedBy(8.dp)) {
            Text(label(ar,"مخزون Grocy — معاينة محلية","Grocy stock — local preview"),style=MaterialTheme.typography.titleMedium)
            Text(label(ar,"افتح JSON من GET /api/stock. المعاينة مؤقتة ولا تتصل بالخادم ولا تغير مخزون التطبيق.","Open JSON from GET /api/stock. Temporary preview only; no server contact or changes to app stock."))
            OutlinedButton(enabled=enabled,onClick=onPick,modifier=Modifier.fillMaxWidth()){Text(label(ar,"فتح ملف مخزون JSON","Open stock JSON"))}
            if(rows!=null) {
                Text(label(ar,"المنتجات: ${rows.size} · دون الحد: ${rows.count{it.low}}","Products: ${rows.size} · below minimum: ${rows.count{it.low}}"))
                OutlinedTextField(query,{query=it.take(100)},label={Text(label(ar,"بحث في المخزون","Search stock"))},modifier=Modifier.fillMaxWidth(),singleLine=true)
                FilterChip(selected=lowOnly,onClick={lowOnly=!lowOnly},label={Text(label(ar,"دون الحد الأدنى","Below minimum"))})
                val filtered=rows.filter{(!lowOnly||it.low)&&it.name.contains(query,ignoreCase=true)}
                filtered.take(20).forEach { row->
                    Text("${row.name} · ${row.amount} / ${row.minimum}")
                    if(row.due.isNotEmpty()) Text(label(ar,"تاريخ الاستحقاق: ${row.due}","Next due: ${row.due}"))
                }
                if(filtered.isEmpty())Text(label(ar,"لا نتائج","No results"))
                if(filtered.size>20)Text(label(ar,"أول 20 من ${filtered.size} — استخدم البحث","First 20 of ${filtered.size} — use search"))
                TextButton(onClick=onClear){Text(label(ar,"مسح المعاينة","Clear preview"))}
            }
        }
    }
}
