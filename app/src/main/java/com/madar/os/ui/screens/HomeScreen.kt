package com.madar.os.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController

data class Section(val id: String, val title: String, val subtitle: String)

val sections = listOf(
    Section("amanah", "أمانة", "الإدارة المالية"),
    Section("amanah-tx", "المعاملات", "الدخل والمصروفات"),
    Section("nahda", "نهضة", "الإنتاجية والمشاريع"),
    Section("lisan", "لسان الأمة", "الترجمة واللغات"),
    Section("iktifa", "اكتفاء", "المخزون المنزلي"),
    Section("madrasa", "مدرسة", "التعليم التفاعلي"),
    Section("aql", "عقل الأمة", "المعرفة"),
    Section("waqf", "وقف المستقبل", "المبادرات المجتمعية"),
    Section("sadaqa", "صدقة مهارة", "التطوع والمهارات"),
    Section("basira", "بصيرة", "التعرف على المنتجات")
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(nav: NavController) {
    Scaffold(
        topBar = { TopAppBar(title = { Text("Nahdat Al-Muslim") }) }
    ) { pad ->
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.padding(pad).padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(sections) { s ->
                Card(
                    onClick = { nav.navigate(s.id) },
                    modifier = Modifier.height(120.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp).fillMaxSize(),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(s.title, style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(4.dp))
                        Text(s.subtitle, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}
