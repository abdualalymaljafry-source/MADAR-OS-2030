package com.madar.os.data

import androidx.room.Entity
import androidx.room.PrimaryKey

// ===== Amanah (Finance) =====
@Entity(tableName = "wallets")
data class Wallet(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val currency: String = "YER",
    val balance: Double = 0.0,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "transactions")
data class Transaction(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val walletId: Long,
    val type: String,
    val amount: Double,
    val category: String = "",
    val note: String = "",
    val date: Long = System.currentTimeMillis(),
    val receiptUri: String? = null
)

@Entity(tableName = "debts")
data class Debt(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val counterparty: String,
    val amount: Double,
    val paid: Double = 0.0,
    val type: String = "owed",
    val dueDate: Long? = null,
    val note: String = ""
)

@Entity(tableName = "budgets")
data class Budget(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val category: String,
    val limitAmount: Double,
    val currency: String = "YER",
    val period: String = "monthly"
)

@Entity(tableName = "savings_goals")
data class SavingsGoal(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val target: Double,
    val current: Double = 0.0,
    val deadline: Long? = null
)

// ===== Nahda (Productivity) =====
@Entity(tableName = "tasks")
data class TaskItem(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String = "",
    val projectId: Long? = null,
    val parentId: Long? = null,
    val priority: Int = 2,
    val dueDate: Long? = null,
    val completed: Boolean = false,
    val reminderAt: Long? = null,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "projects")
data class Project(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val description: String = "",
    val goal: String = "",
    val status: String = "active"
)

@Entity(tableName = "habits")
data class Habit(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val frequency: String = "daily",
    val streak: Int = 0
)

@Entity(tableName = "habit_logs")
data class HabitLog(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val habitId: Long,
    val date: Long,
    val completed: Boolean = false
)

@Entity(tableName = "focus_sessions")
data class FocusSession(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val taskId: Long? = null,
    val durationMinutes: Int,
    val startedAt: Long,
    val endedAt: Long? = null
)

// ===== Lisan (Translation) =====
@Entity(tableName = "translation_history")
data class TranslationHistory(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sourceText: String,
    val translatedText: String,
    val sourceLang: String,
    val targetLang: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "vocab_cards")
data class VocabCard(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val word: String,
    val translation: String,
    val language: String,
    val ease: Float = 2.5f,
    val intervalDays: Int = 1,
    val nextReview: Long = System.currentTimeMillis()
)

// ===== Iktifa (Inventory) =====
@Entity(tableName = "inventory_items")
data class InventoryItem(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val category: String = "",
    val quantity: Double = 0.0,
    val unit: String = "pcs",
    val expiryDate: Long? = null,
    val minQuantity: Double = 0.0,
    val location: String = ""
)

@Entity(tableName = "shopping_items")
data class ShoppingItem(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val quantity: Double = 1.0,
    val unit: String = "pcs",
    val checked: Boolean = false
)

@Entity(tableName = "price_records")
data class PriceRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val itemName: String,
    val store: String = "",
    val price: Double,
    val currency: String = "YER",
    val unit: String = "pcs",
    val date: Long = System.currentTimeMillis()
)

// ===== Madrasa (Education) =====
@Entity(tableName = "lessons")
data class Lesson(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val subject: String,
    val level: String,
    val content: String,
    val order: Int = 0,
    val downloaded: Boolean = false
)

@Entity(tableName = "quiz_attempts")
data class QuizAttempt(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val lessonId: Long,
    val score: Int,
    val total: Int,
    val timestamp: Long = System.currentTimeMillis()
)

// ===== Aql (Knowledge) =====
@Entity(tableName = "articles")
data class Article(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val content: String,
    val category: String = "",
    val sourceUrl: String = "",
    val license: String = ""
)

@Entity(tableName = "notes")
data class Note(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val articleId: Long? = null,
    val content: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "favorites")
data class Favorite(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val itemType: String,
    val itemId: Long
)

// ===== Waqf (Community) =====
@Entity(tableName = "initiatives")
data class Initiative(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val description: String = "",
    val goal: String = "",
    val status: String = "active",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "milestones")
data class Milestone(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val initiativeId: Long,
    val title: String,
    val dueDate: Long? = null,
    val done: Boolean = false
)

@Entity(tableName = "risks")
data class Risk(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val initiativeId: Long,
    val description: String,
    val severity: Int = 2,
    val mitigation: String = ""
)

// ===== Sadaqa (Skills) =====
@Entity(tableName = "skill_profiles")
data class SkillProfile(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val skills: String = "",
    val bio: String = ""
)

@Entity(tableName = "opportunities")
data class Opportunity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String = "",
    val neededSkills: String = "",
    val schedule: String = ""
)

@Entity(tableName = "volunteer_sessions")
data class VolunteerSession(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val profileId: Long,
    val opportunityId: Long,
    val hours: Double,
    val date: Long = System.currentTimeMillis(),
    val notes: String = ""
)

// ===== Basira (Products) =====
@Entity(tableName = "products")
data class Product(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val barcode: String,
    val name: String = "",
    val brand: String = "",
    val quantity: String = "",
    val imageUrl: String = "",
    val source: String = "Open Food Facts",
    val license: String = "ODbL 1.0",
    val lastUpdated: String = ""
)

@Entity(tableName = "scan_history")
data class ScanHistory(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val barcode: String,
    val timestamp: Long = System.currentTimeMillis()
)
