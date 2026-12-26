package com.madar.os.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.madar.os.data.AmanahRepository
import com.madar.os.data.Transaction
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

/** Room integration preview route. The launcher continues using the original decimal LocalStore. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AmanahTransactionsScreen(repo:AmanahRepository) {
    val wallets by repo.wallets().collectAsStateWithLifecycle(initialValue=emptyList())
    val transactions by repo.transactions().collectAsStateWithLifecycle(initialValue=emptyList())
    val scope=rememberCoroutineScope()
    var showDialog by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf("") }
    var deleting by remember { mutableStateOf<Transaction?>(null) }
    Scaffold(topBar={TopAppBar(title={Text("المعاملات")})},
        floatingActionButton={FloatingActionButton(onClick={if(wallets.isNotEmpty())showDialog=true else error="أنشئ محفظة أولاً"}){Text("+")}}) { pad ->
        LazyColumn(Modifier.padding(pad).padding(16.dp),verticalArrangement=Arrangement.spacedBy(8.dp)){
            if(error.isNotBlank())item{Text(error,color=MaterialTheme.colorScheme.error)}
            items(transactions,key={it.id}){t->
                val wallet=wallets.firstOrNull{it.id==t.walletId}
                ListItem(headlineContent={Text((if(t.type=="income")"دخل" else "مصروف")+" • "+t.amount+" "+(wallet?.currency?:""))},
                    supportingContent={Text(listOf(wallet?.name.orEmpty(),t.category,t.note).filter{it.isNotBlank()}.joinToString(" • "))},
                    trailingContent={TextButton(enabled=!busy,onClick={deleting=t}){Text("حذف")}})
            }
        }
    }
    if(showDialog){
        var walletId by remember{mutableStateOf(wallets.firstOrNull()?.id ?: 0L)}
        var type by remember{mutableStateOf("expense")}
        var amount by remember{mutableStateOf("")}
        var category by remember{mutableStateOf("")}
        var note by remember{mutableStateOf("")}
        var expanded by remember{mutableStateOf(false)}
        AlertDialog(onDismissRequest={if(!busy)showDialog=false},title={Text("معاملة جديدة")},text={
            Column(verticalArrangement=Arrangement.spacedBy(4.dp)){
                Box{
                    OutlinedButton(enabled=!busy,onClick={expanded=true}){Text(wallets.firstOrNull{it.id==walletId}?.name?:"اختر محفظة")}
                    DropdownMenu(expanded=expanded,onDismissRequest={expanded=false}){
                        wallets.forEach{w->DropdownMenuItem(text={Text(w.name+" • "+w.currency)},onClick={walletId=w.id;expanded=false})}
                    }
                }
                Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){
                    FilterChip(type=="income",{type="income"},{Text("دخل")})
                    FilterChip(type=="expense",{type="expense"},{Text("مصروف")})
                }
                OutlinedTextField(amount,{amount=it.take(18)},label={Text("المبلغ")})
                OutlinedTextField(category,{category=it.take(80)},label={Text("الفئة")})
                OutlinedTextField(note,{note=it.take(2000)},label={Text("ملاحظة")})
            }
        },confirmButton={TextButton(enabled=!busy&&wallets.any{it.id==walletId}&&
            amount.toBigDecimalOrNull()?.let{it.signum()>0&&it.scale() in 0..4&&it.precision()<=15}==true,onClick={
                val value=amount.toDoubleOrNull() ?: return@TextButton
                busy=true;error=""
                scope.launch{
                    try{repo.addTransaction(Transaction(walletId=walletId,type=type,amount=value,category=category,note=note));showDialog=false}
                    catch(e:CancellationException){throw e}
                    catch(_:Exception){error="تعذر حفظ المعاملة";showDialog=false}
                    finally{busy=false}
                }
            }){Text("حفظ")}},dismissButton={TextButton(enabled=!busy,onClick={showDialog=false}){Text("إلغاء")}})
    }
    deleting?.let { transaction ->
        AlertDialog(onDismissRequest={deleting=null},title={Text("حذف المعاملة؟")},
            text={Text("سيُحذف هذا السجل فقط.")},confirmButton={TextButton(onClick={
                deleting=null;busy=true;scope.launch{
                    try{repo.deleteTransaction(transaction)}
                    catch(e:CancellationException){throw e}
                    catch(_:Exception){error="تعذر حذف المعاملة"}
                    finally{busy=false}
                }
            }){Text("حذف")}},dismissButton={TextButton(onClick={deleting=null}){Text("إلغاء")}})
    }
}
