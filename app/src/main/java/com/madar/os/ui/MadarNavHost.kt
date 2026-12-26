package com.madar.os.ui

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.madar.os.data.*
import com.madar.os.ui.screens.*

@Composable
fun MadarNavHost(navController: NavHostController, database: AppDatabase) {
    NavHost(navController, startDestination = "home") {
        composable("home") { HomeScreen(navController) }
        composable("amanah") { AmanahScreen(AmanahRepository(database)) }
        composable("amanah-tx") { AmanahTransactionsScreen(AmanahRepository(database)) }
        composable("nahda") { NahdaScreen(NahdaRepository(database)) }
        composable("lisan") { LisanScreen(LisanRepository(database)) }
        composable("iktifa") { IktifaScreen(IktifaRepository(database)) }
        composable("madrasa") { MadrasaScreen(MadrasaRepository(database)) }
        composable("aql") { AqlScreen(AqlRepository(database)) }
        composable("waqf") { WaqfScreen(WaqfRepository(database)) }
        composable("sadaqa") { SadaqaScreen(SadaqaRepository(database)) }
        composable("basira") { BasiraScreen(BasiraRepository(database)) }
    }
}
