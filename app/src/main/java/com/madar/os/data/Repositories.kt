package com.madar.os.data

import kotlinx.coroutines.flow.Flow
import androidx.room.withTransaction

class AmanahRepository(private val db: AppDatabase) {
    fun wallets(): Flow<List<Wallet>> = db.walletDao().all()
    fun transactions(): Flow<List<Transaction>> = db.transactionDao().all()
    fun debts(): Flow<List<Debt>> = db.debtDao().all()
    fun budgets(): Flow<List<Budget>> = db.budgetDao().all()
    fun goals(): Flow<List<SavingsGoal>> = db.savingsGoalDao().all()
    suspend fun addWallet(w: Wallet) = db.walletDao().insert(w)
    suspend fun addTransaction(t: Transaction) = db.transactionDao().insert(t)
    suspend fun addDebt(d: Debt) = db.debtDao().insert(d)
    suspend fun addBudget(b: Budget) = db.budgetDao().insert(b)
    suspend fun addGoal(g: SavingsGoal) = db.savingsGoalDao().insert(g)
    suspend fun deleteWallet(w: Wallet) = db.walletDao().delete(w)
    suspend fun deleteTransaction(t: Transaction) = db.transactionDao().delete(t)
    suspend fun deleteDebt(d: Debt) = db.debtDao().delete(d)
    suspend fun deleteBudget(b: Budget) = db.budgetDao().delete(b)
    suspend fun deleteGoal(g: SavingsGoal) = db.savingsGoalDao().delete(g)
}

class NahdaRepository(private val db: AppDatabase) {
    fun tasks(): Flow<List<TaskItem>> = db.taskDao().all()
    fun projects(): Flow<List<Project>> = db.projectDao().all()
    fun habits(): Flow<List<Habit>> = db.habitDao().all()
    fun focusSessions(): Flow<List<FocusSession>> = db.focusSessionDao().all()
    suspend fun addTask(t: TaskItem) = db.taskDao().insert(t)
    suspend fun addProject(p: Project) = db.projectDao().insert(p)
    suspend fun addHabit(h: Habit) = db.habitDao().insert(h)
    suspend fun addFocus(s: FocusSession) = db.focusSessionDao().insert(s)
    suspend fun updateTask(t: TaskItem) = db.taskDao().update(t)
    suspend fun deleteTask(t: TaskItem) = db.taskDao().delete(t)
}

class LisanRepository(private val db: AppDatabase) {
    fun history(): Flow<List<TranslationHistory>> = db.translationHistoryDao().all()
    fun vocab(): Flow<List<VocabCard>> = db.vocabCardDao().all()
    suspend fun addHistory(h: TranslationHistory) = db.translationHistoryDao().insert(h)
    suspend fun addVocab(v: VocabCard) = db.vocabCardDao().insert(v)
    suspend fun updateVocab(v: VocabCard) = db.vocabCardDao().update(v)
    suspend fun deleteVocab(v: VocabCard) = db.vocabCardDao().delete(v)
}

class IktifaRepository(private val db: AppDatabase) {
    fun inventory(): Flow<List<InventoryItem>> = db.inventoryDao().all()
    fun shopping(): Flow<List<ShoppingItem>> = db.shoppingDao().all()
    fun prices(): Flow<List<PriceRecord>> = db.priceDao().all()
    suspend fun addItem(i: InventoryItem) = db.inventoryDao().insert(i)
    suspend fun updateItem(i: InventoryItem) = db.inventoryDao().update(i)
    suspend fun deleteItem(i: InventoryItem) = db.inventoryDao().delete(i)
    suspend fun addShopping(s: ShoppingItem) = db.shoppingDao().insert(s)
    suspend fun updateShopping(s: ShoppingItem) = db.shoppingDao().update(s)
    suspend fun addPrice(p: PriceRecord) = db.priceDao().insert(p)
}

class MadrasaRepository(private val db: AppDatabase) {
    fun lessons(): Flow<List<Lesson>> = db.lessonDao().all()
    fun attempts(): Flow<List<QuizAttempt>> = db.quizAttemptDao().all()
    suspend fun addLesson(l: Lesson) = db.lessonDao().insert(l)
    suspend fun deleteLesson(l: Lesson) = db.lessonDao().delete(l)
    suspend fun addAttempt(a: QuizAttempt) = db.quizAttemptDao().insert(a)
}

class AqlRepository(private val db: AppDatabase) {
    fun articles(): Flow<List<Article>> = db.articleDao().all()
    fun notes(): Flow<List<Note>> = db.noteDao().all()
    fun favorites(): Flow<List<Favorite>> = db.favoriteDao().all()
    suspend fun addArticle(a: Article) = db.articleDao().insert(a)
    suspend fun deleteArticle(a: Article) = db.articleDao().delete(a)
    suspend fun addNote(n: Note) = db.noteDao().insert(n)
    suspend fun addFavorite(f: Favorite) = db.favoriteDao().insert(f)
    suspend fun deleteFavorite(f: Favorite) = db.favoriteDao().delete(f)
}

class WaqfRepository(private val db: AppDatabase) {
    fun initiatives(): Flow<List<Initiative>> = db.initiativeDao().all()
    suspend fun addInitiative(i: Initiative) = db.initiativeDao().insert(i)
    suspend fun deleteInitiative(i: Initiative) = db.initiativeDao().delete(i)
    fun milestones(initId: Long) = db.milestoneDao().forInitiative(initId)
    suspend fun addMilestone(m: Milestone) = db.milestoneDao().insert(m)
}

class SadaqaRepository(private val db: AppDatabase) {
    fun profiles(): Flow<List<SkillProfile>> = db.skillProfileDao().all()
    fun opportunities(): Flow<List<Opportunity>> = db.opportunityDao().all()
    fun sessions(): Flow<List<VolunteerSession>> = db.volunteerSessionDao().all()
    suspend fun addProfile(p: SkillProfile) = db.skillProfileDao().insert(p)
    suspend fun addOpportunity(o: Opportunity) = db.opportunityDao().insert(o)
    suspend fun addSession(s: VolunteerSession) = db.volunteerSessionDao().insert(s)
}

class BasiraRepository(private val db: AppDatabase) {
    fun products(): Flow<List<Product>> = db.productDao().all()
    fun scans(): Flow<List<ScanHistory>> = db.scanHistoryDao().all()
    suspend fun byBarcode(code: String): Product? = db.productDao().byBarcode(code)
    suspend fun upsert(p: Product): Long = db.withTransaction {
        require(com.madar.core.Domain.validGtin(p.barcode))
        val existing = db.productDao().byBarcode(p.barcode)
        db.productDao().upsert(p.copy(id=existing?.id ?: 0L))
    }
    suspend fun logScan(s: ScanHistory) = db.scanHistoryDao().insert(s)
}
