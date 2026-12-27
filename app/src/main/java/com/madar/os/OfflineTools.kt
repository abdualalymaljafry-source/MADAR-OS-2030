package com.madar.os

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.madar.core.Domain
import com.madar.core.SectionTools
import com.madar.core.SectionTools.Tool

private fun loc(ar:Boolean,a:String,e:String)=if(ar)a else e
private data class ToolCopy(val title:String,val first:String,val second:String,val unit:String)
private fun copy(t:Tool,ar:Boolean):ToolCopy {
    fun l(a:String,e:String)=loc(ar,a,e)
    return when(t) {
        Tool.BUDGET_REMAINING -> ToolCopy(l("حاسبة المتبقي من الميزانية","Budget remainder"),l("المبلغ المتاح","Available amount"),l("المصروف بنفس العملة","Spent in same currency"),l("المتبقي بنفس العملة","Remaining, same currency"))
        Tool.GOAL_PROGRESS -> ToolCopy(l("نسبة إنجاز الهدف","Goal progress"),l("المنجز","Completed"),l("المطلوب الإجمالي","Total required"),"%")
        Tool.RESTOCK -> ToolCopy(l("حاسبة إعادة التوريد","Restock calculator"),l("الكمية الموجودة","Current quantity"),l("الكمية المستهدفة","Target quantity"),l("الكمية المطلوبة","Quantity needed"))
        Tool.UNIT_PRICE -> ToolCopy(l("سعر الوحدة","Unit price"),l("السعر الإجمالي","Total price"),l("الكمية (نفس الوحدة)","Quantity (same unit)"),l("السعر لكل وحدة","Price per unit"))
        Tool.STUDY_SCORE -> ToolCopy(l("حاسبة درجة الاختبار","Test score"),l("الدرجات المحصلة","Points earned"),l("الدرجة الكلية","Total points"),"%")
        Tool.READING_MINUTES -> ToolCopy(l("مدة القراءة التقديرية","Estimated reading time"),l("عدد الكلمات","Word count"),l("كلمات في الدقيقة","Words per minute"),l("دقيقة تقريبًا","Approx. minutes"))
        Tool.INITIATIVE_PROGRESS -> ToolCopy(l("تقدم المبادرة","Initiative progress"),l("المتحقق","Achieved"),l("الهدف الإجمالي بنفس الوحدة","Total goal in same unit"),"%")
        Tool.VOLUNTEER_HOURS -> ToolCopy(l("تحويل وقت التطوع","Volunteer time"),l("الساعات","Hours"),l("الدقائق (أقل من 60)","Minutes (under 60)"),l("ساعة عشرية","Decimal hours"))
        Tool.BARCODE_VALID -> ToolCopy(l("فحص بنية الباركود","Barcode checksum"),l("رقم GTIN","GTIN code"),"","")
    }
}

@Composable internal fun SectionOfflineTools(section:Domain.Section,ar:Boolean) {
    val tools=remember(section){SectionTools.forSection(section)}
    if(tools.isEmpty())return
    var selected by rememberSaveable(section.name){mutableStateOf(tools.first().name)}
    val tool=tools.firstOrNull{it.name==selected}?:tools.first()
    val labels=copy(tool,ar)
    var expanded by rememberSaveable(section.name){mutableStateOf(false)}
    ElevatedCard(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp),verticalArrangement=Arrangement.spacedBy(8.dp)) {
            Text(loc(ar,"أدوات عملية بلا إنترنت","Practical offline tools"),fontWeight=FontWeight.Bold)
            OutlinedButton(onClick={expanded=!expanded},modifier=Modifier.fillMaxWidth()) {
                Text(if(expanded)loc(ar,"إخفاء الأدوات","Hide tools")else loc(ar,"فتح الأدوات","Open tools"))
            }
            if(expanded) {
                if(tools.size>1)tools.forEach { t ->
                    FilterChip(selected=tool==t,onClick={selected=t.name},label={Text(copy(t,ar).title)})
                }
                Text(labels.title,style=MaterialTheme.typography.titleMedium)
                key(tool) {
                    var first by rememberSaveable{mutableStateOf("")}
                    var second by rememberSaveable{mutableStateOf("")}
                    var result by rememberSaveable{mutableStateOf<String?>(null)}
                    var error by rememberSaveable{mutableStateOf(false)}
                    OutlinedTextField(first,{first=it.take(32);result=null;error=false},label={Text(labels.first)},singleLine=true,modifier=Modifier.fillMaxWidth(),keyboardOptions=KeyboardOptions(keyboardType=if(tool==Tool.BARCODE_VALID)KeyboardType.Number else KeyboardType.Decimal))
                    if(tool.inputs==2)OutlinedTextField(second,{second=it.take(32);result=null;error=false},label={Text(labels.second)},singleLine=true,modifier=Modifier.fillMaxWidth(),keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.Decimal))
                    Button(enabled=first.isNotBlank()&&(tool.inputs==1||second.isNotBlank()),onClick={
                        try{result=SectionTools.calculate(tool,first,second);error=false}catch(_:IllegalArgumentException){result=null;error=true}
                    },modifier=Modifier.fillMaxWidth()){Text(loc(ar,"احسب","Calculate"))}
                    if(error)Text(loc(ar,"راجع الأرقام: لا قسمة على صفر، ولا قيم سالبة أو مجموع غير صحيح.","Check inputs: no division by zero, negative values or invalid totals."),color=MaterialTheme.colorScheme.error)
                    result?.let { r->
                        val display=if(tool==Tool.BARCODE_VALID) {
                            if(r=="VALID")loc(ar,"بنية الرمز صحيحة، وهذا لا يثبت أصل المنتج أو سلامته.","Valid checksum; this does not verify product origin or safety.")
                            else loc(ar,"رمز غير صالح","Invalid checksum")
                        } else r+" "+labels.unit
                        Text(display,style=MaterialTheme.typography.headlineSmall,color=MaterialTheme.colorScheme.primary)
                    }
                }
            }
        }
    }
}

@Composable internal fun MathDrill(ar:Boolean) {
    var level by rememberSaveable{mutableIntStateOf(1)}
    var index by rememberSaveable{mutableIntStateOf(0)}
    var score by rememberSaveable{mutableIntStateOf(0)}
    var input by rememberSaveable{mutableStateOf("")}
    var checked by rememberSaveable{mutableStateOf(false)}
    var correct by rememberSaveable{mutableStateOf(false)}
    val questions=remember(level){SectionTools.drill(level)}
    val focus=LocalFocusManager.current
    fun verify(){
        if(checked || input.isBlank() || index>=questions.size)return
        correct=SectionTools.checkAnswer(questions[index],input)
        if(correct)score++
        checked=true
        focus.clearFocus()
    }
    fun reset(newLevel:Int){level=newLevel;index=0;score=0;input="";checked=false;correct=false}
    ElevatedCard(Modifier.fillMaxWidth()){
        Column(Modifier.padding(16.dp),verticalArrangement=Arrangement.spacedBy(8.dp)){
            Text(loc(ar,"تدريب الحساب التفاعلي","Interactive arithmetic drill"),fontWeight=FontWeight.Bold)
            Row(horizontalArrangement=Arrangement.spacedBy(8.dp)){
                (1..3).forEach{ n -> FilterChip(selected=n==level,onClick={reset(n)},label={Text(n.toString())}) }
            }
            Text(loc(ar,"المستوى $level • الإجابات الصحيحة $score","Level $level • Correct $score"))
            LinearProgressIndicator(progress={index.toFloat()/questions.size},modifier=Modifier.fillMaxWidth())
            if(index>=questions.size){
                Text(loc(ar,"النتيجة: $score من ${questions.size}","Score: $score / ${questions.size}"),style=MaterialTheme.typography.titleLarge)
                Button(onClick={reset(level)}){Text(loc(ar,"ابدأ من جديد","Restart"))}
            } else {
                val question=questions[index]
                Text("${index+1} / ${questions.size}")
                Text(question.prompt,modifier=Modifier.testTag("math-question"),style=MaterialTheme.typography.headlineMedium)
                OutlinedTextField(input,{input=it.take(6)},label={Text(loc(ar,"الإجابة","Answer"))},singleLine=true,enabled=!checked,keyboardOptions=KeyboardOptions(keyboardType=KeyboardType.Number,imeAction=ImeAction.Done),keyboardActions=KeyboardActions(onDone={verify()}),modifier=Modifier.fillMaxWidth().testTag("math-answer"))
                if(checked){
                    val feedback=remember{BringIntoViewRequester()}
                    LaunchedEffect(question){feedback.bringIntoView()}
                    Text(if(correct)loc(ar,"إجابة صحيحة","Correct")else loc(ar,"الإجابة الصحيحة: ${question.answer}","Correct answer: ${question.answer}"),modifier=Modifier.testTag("math-feedback").bringIntoViewRequester(feedback),color=if(correct)MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error)
                    Button(modifier=Modifier.fillMaxWidth().testTag("math-next"),onClick={index++;input="";checked=false;correct=false}){Text(loc(ar,"السؤال التالي","Next question"))}
                } else Button(modifier=Modifier.fillMaxWidth().testTag("math-check"),enabled=input.isNotBlank(),onClick={verify()}){Text(loc(ar,"تحقق","Check"))}
            }
        }
    }
}
