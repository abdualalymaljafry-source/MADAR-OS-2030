package com.madar.os.data

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [
        Wallet::class, Transaction::class, Debt::class, Budget::class, SavingsGoal::class,
        TaskItem::class, Project::class, Habit::class, HabitLog::class, FocusSession::class,
        TranslationHistory::class, VocabCard::class,
        InventoryItem::class, ShoppingItem::class, PriceRecord::class,
        Lesson::class, QuizAttempt::class,
        Article::class, Note::class, Favorite::class,
        Initiative::class, Milestone::class, Risk::class,
        SkillProfile::class, Opportunity::class, VolunteerSession::class,
        Product::class, ScanHistory::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun walletDao(): WalletDao
    abstract fun transactionDao(): TransactionDao
    abstract fun debtDao(): DebtDao
    abstract fun budgetDao(): BudgetDao
    abstract fun savingsGoalDao(): SavingsGoalDao
    abstract fun taskDao(): TaskDao
    abstract fun projectDao(): ProjectDao
    abstract fun habitDao(): HabitDao
    abstract fun habitLogDao(): HabitLogDao
    abstract fun focusSessionDao(): FocusSessionDao
    abstract fun translationHistoryDao(): TranslationHistoryDao
    abstract fun vocabCardDao(): VocabCardDao
    abstract fun inventoryDao(): InventoryDao
    abstract fun shoppingDao(): ShoppingDao
    abstract fun priceDao(): PriceDao
    abstract fun lessonDao(): LessonDao
    abstract fun quizAttemptDao(): QuizAttemptDao
    abstract fun articleDao(): ArticleDao
    abstract fun noteDao(): NoteDao
    abstract fun favoriteDao(): FavoriteDao
    abstract fun initiativeDao(): InitiativeDao
    abstract fun milestoneDao(): MilestoneDao
    abstract fun riskDao(): RiskDao
    abstract fun skillProfileDao(): SkillProfileDao
    abstract fun opportunityDao(): OpportunityDao
    abstract fun volunteerSessionDao(): VolunteerSessionDao
    abstract fun productDao(): ProductDao
    abstract fun scanHistoryDao(): ScanHistoryDao
}
