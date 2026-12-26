package com.madar.os.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface WalletDao {
    @Query("SELECT * FROM wallets ORDER BY id DESC") fun all(): Flow<List<Wallet>>
    @Insert suspend fun insert(w: Wallet): Long
    @Delete suspend fun delete(w: Wallet)
}

@Dao
interface TransactionDao {
    @Query("SELECT * FROM transactions ORDER BY date DESC") fun all(): Flow<List<Transaction>>
    @Insert suspend fun insert(t: Transaction): Long
    @Delete suspend fun delete(t: Transaction)
}

@Dao
interface DebtDao {
    @Query("SELECT * FROM debts ORDER BY id DESC") fun all(): Flow<List<Debt>>
    @Insert suspend fun insert(d: Debt): Long
    @Update suspend fun update(d: Debt)
    @Delete suspend fun delete(d: Debt)
}

@Dao
interface BudgetDao {
    @Query("SELECT * FROM budgets") fun all(): Flow<List<Budget>>
    @Insert suspend fun insert(b: Budget): Long
    @Delete suspend fun delete(b: Budget)
}

@Dao
interface SavingsGoalDao {
    @Query("SELECT * FROM savings_goals") fun all(): Flow<List<SavingsGoal>>
    @Insert suspend fun insert(g: SavingsGoal): Long
    @Delete suspend fun delete(g: SavingsGoal)
}

@Dao
interface TaskDao {
    @Query("SELECT * FROM tasks ORDER BY completed, dueDate") fun all(): Flow<List<TaskItem>>
    @Insert suspend fun insert(t: TaskItem): Long
    @Update suspend fun update(t: TaskItem)
    @Delete suspend fun delete(t: TaskItem)
}

@Dao
interface ProjectDao {
    @Query("SELECT * FROM projects") fun all(): Flow<List<Project>>
    @Insert suspend fun insert(p: Project): Long
    @Delete suspend fun delete(p: Project)
}

@Dao
interface HabitDao {
    @Query("SELECT * FROM habits") fun all(): Flow<List<Habit>>
    @Insert suspend fun insert(h: Habit): Long
    @Delete suspend fun delete(h: Habit)
}

@Dao
interface HabitLogDao {
    @Query("SELECT * FROM habit_logs WHERE habitId = :id ORDER BY date DESC")
    fun forHabit(id: Long): Flow<List<HabitLog>>
    @Insert suspend fun insert(l: HabitLog): Long
}

@Dao
interface FocusSessionDao {
    @Query("SELECT * FROM focus_sessions ORDER BY startedAt DESC")
    fun all(): Flow<List<FocusSession>>
    @Insert suspend fun insert(s: FocusSession): Long
}

@Dao
interface TranslationHistoryDao {
    @Query("SELECT * FROM translation_history ORDER BY timestamp DESC")
    fun all(): Flow<List<TranslationHistory>>
    @Insert suspend fun insert(t: TranslationHistory): Long
    @Delete suspend fun delete(t: TranslationHistory)
}

@Dao
interface VocabCardDao {
    @Query("SELECT * FROM vocab_cards ORDER BY nextReview")
    fun all(): Flow<List<VocabCard>>
    @Insert suspend fun insert(v: VocabCard): Long
    @Update suspend fun update(v: VocabCard)
    @Delete suspend fun delete(v: VocabCard)
}

@Dao
interface InventoryDao {
    @Query("SELECT * FROM inventory_items ORDER BY name")
    fun all(): Flow<List<InventoryItem>>
    @Insert suspend fun insert(i: InventoryItem): Long
    @Update suspend fun update(i: InventoryItem)
    @Delete suspend fun delete(i: InventoryItem)
}

@Dao
interface ShoppingDao {
    @Query("SELECT * FROM shopping_items") fun all(): Flow<List<ShoppingItem>>
    @Insert suspend fun insert(i: ShoppingItem): Long
    @Update suspend fun update(i: ShoppingItem)
    @Delete suspend fun delete(i: ShoppingItem)
}

@Dao
interface PriceDao {
    @Query("SELECT * FROM price_records ORDER BY date DESC")
    fun all(): Flow<List<PriceRecord>>
    @Insert suspend fun insert(p: PriceRecord): Long
}

@Dao
interface LessonDao {
    @Query("SELECT * FROM lessons ORDER BY subject, `order`")
    fun all(): Flow<List<Lesson>>
    @Insert suspend fun insert(l: Lesson): Long
    @Delete suspend fun delete(l: Lesson)
}

@Dao
interface QuizAttemptDao {
    @Query("SELECT * FROM quiz_attempts ORDER BY timestamp DESC")
    fun all(): Flow<List<QuizAttempt>>
    @Insert suspend fun insert(q: QuizAttempt): Long
}

@Dao
interface ArticleDao {
    @Query("SELECT * FROM articles ORDER BY title") fun all(): Flow<List<Article>>
    @Insert suspend fun insert(a: Article): Long
    @Delete suspend fun delete(a: Article)
}

@Dao
interface NoteDao {
    @Query("SELECT * FROM notes ORDER BY timestamp DESC") fun all(): Flow<List<Note>>
    @Insert suspend fun insert(n: Note): Long
}

@Dao
interface FavoriteDao {
    @Query("SELECT * FROM favorites") fun all(): Flow<List<Favorite>>
    @Insert suspend fun insert(f: Favorite): Long
    @Delete suspend fun delete(f: Favorite)
}

@Dao
interface InitiativeDao {
    @Query("SELECT * FROM initiatives") fun all(): Flow<List<Initiative>>
    @Insert suspend fun insert(i: Initiative): Long
    @Delete suspend fun delete(i: Initiative)
}

@Dao
interface MilestoneDao {
    @Query("SELECT * FROM milestones WHERE initiativeId = :initId")
    fun forInitiative(initId: Long): Flow<List<Milestone>>
    @Insert suspend fun insert(m: Milestone): Long
    @Update suspend fun update(m: Milestone)
}

@Dao
interface RiskDao {
    @Query("SELECT * FROM risks WHERE initiativeId = :initId")
    fun forInitiative(initId: Long): Flow<List<Risk>>
    @Insert suspend fun insert(r: Risk): Long
}

@Dao
interface SkillProfileDao {
    @Query("SELECT * FROM skill_profiles") fun all(): Flow<List<SkillProfile>>
    @Insert suspend fun insert(s: SkillProfile): Long
    @Delete suspend fun delete(s: SkillProfile)
}

@Dao
interface OpportunityDao {
    @Query("SELECT * FROM opportunities") fun all(): Flow<List<Opportunity>>
    @Insert suspend fun insert(o: Opportunity): Long
    @Delete suspend fun delete(o: Opportunity)
}

@Dao
interface VolunteerSessionDao {
    @Query("SELECT * FROM volunteer_sessions ORDER BY date DESC")
    fun all(): Flow<List<VolunteerSession>>
    @Insert suspend fun insert(v: VolunteerSession): Long
}

@Dao
interface ProductDao {
    @Query("SELECT * FROM products ORDER BY name") fun all(): Flow<List<Product>>
    @Query("SELECT * FROM products WHERE barcode = :code LIMIT 1")
    suspend fun byBarcode(code: String): Product?
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(p: Product): Long
}

@Dao
interface ScanHistoryDao {
    @Query("SELECT * FROM scan_history ORDER BY timestamp DESC")
    fun all(): Flow<List<ScanHistory>>
    @Insert suspend fun insert(s: ScanHistory): Long
}
