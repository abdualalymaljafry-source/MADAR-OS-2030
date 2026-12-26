# MADAR OS 2030 — v0.5 Production Integration Package

## 🤖 TASK FOR AI AGENT (اقرأ هذا أولاً)

You are an AI agent with GitHub repository write access. Your task is to apply the code files below to the repository and verify the result.

### Repository
- URL: `https://github.com/abdualalymaljafry-source/MADAR-OS-2030`
- Base branch: `development/v0.5-complete-integration`
- New branch to create: `feature/v0.5-production-integration`
- Application ID: `com.madar.os`

### CRITICAL RULES (لا تُخرق)
1. **DO NOT** force-push or delete any existing branch.
2. **DO NOT** delete or overwrite any of these existing paths: `core/`, `scripts/`, `PROJECT_STATE.md`, `PROGRESS.md`, `TEST_REPORT.md`, `RELEASE_READINESS.md`, `DATA_SOURCES.md`, `LICENSE_REPORT.md`, `docs/`, `config/`, `reference/`, or the 940-card content file.
3. If a file path in the manifest ALREADY EXISTS in the base branch → **DO NOT overwrite**. Instead write it to `<path>.new` and report it. The owner will review.
4. Do not invent test results, commit hashes, or statistics.
5. Do not run `git push --force`.
6. Commit with a clear message and report the real commit hash.

### EXECUTION SEQUENCE
```
1. git clone https://github.com/abdualalymaljafry-source/MADAR-OS-2030
2. cd MADAR-OS-2030
3. git checkout development/v0.5-complete-integration
4. git pull
5. git checkout -b feature/v0.5-production-integration
6. Apply all files listed in "FILES" section below:
   - For each file: if path exists → save as <path>.new; else create normally.
7. Download the two traineddata files (see "BINARY ASSETS" section).
8. Inspect settings.gradle.kts and root build.gradle.kts.
   - Confirm they declare `pluginManagement` with `gradlePluginPortal()` and `mavenCentral()`.
   - If missing, add the following block at the top of settings.gradle.kts:
     pluginManagement {
         repositories {
             gradlePluginPortal()
             google()
             mavenCentral()
         }
     }
   - DO NOT modify anything else in settings.gradle.kts.
9. git add -A
10. git commit -m "feat(v0.5): production integration — security, DB, OCR, translation, 9 sections"
11. git push -u origin feature/v0.5-production-integration
12. Open a Pull Request to development/v0.5-complete-integration with title:
    "feat(v0.5): production integration package"
```

### REPORTING (what to send back to the owner)
After execution, produce a report containing:
- List of files CREATED (full paths).
- List of files that EXISTED (saved as `.new`) — with full paths.
- Final commit hash on `feature/v0.5-production-integration`.
- Link to the opened Pull Request.
- Any error encountered (do not hide failures).

---

## 📁 FILE MANIFEST

| # | Path | Type |
|---|---|---|
| 1 | `.circleci/config.yml` | YAML |
| 2 | `.gitignore` | append |
| 3 | `app/build.gradle.kts` | Kotlin DSL |
| 4 | `app/proguard-rules.pro` | ProGuard |
| 5 | `app/src/main/AndroidManifest.xml` | XML (patch) |
| 6 | `app/src/main/java/com/madar/os/MadarApplication.kt` | Kotlin |
| 7 | `app/src/main/java/com/madar/os/MainActivity.kt` | Kotlin |
| 8 | `app/src/main/java/com/madar/os/security/DatabaseKeyManager.kt` | Kotlin |
| 9 | `app/src/main/java/com/madar/os/security/SecureDatabase.kt` | Kotlin |
| 10 | `app/src/main/java/com/madar/os/data/Entities.kt` | Kotlin |
| 11 | `app/src/main/java/com/madar/os/data/Daos.kt` | Kotlin |
| 12 | `app/src/main/java/com/madar/os/data/AppDatabase.kt` | Kotlin |
| 13 | `app/src/main/java/com/madar/os/data/Repositories.kt` | Kotlin |
| 14 | `app/src/main/java/com/madar/os/ocr/OcrEngine.kt` | Kotlin |
| 15 | `app/src/main/java/com/madar/os/translation/TranslationEngine.kt` | Kotlin |
| 16 | `app/src/main/java/com/madar/os/products/OpenFoodFactsClient.kt` | Kotlin |
| 17 | `app/src/main/java/com/madar/os/scanner/BarcodeScanner.kt` | Kotlin |
| 18 | `app/src/main/java/com/madar/os/ui/theme/Theme.kt` | Kotlin |
| 19 | `app/src/main/java/com/madar/os/ui/MadarNavHost.kt` | Kotlin |
| 20 | `app/src/main/java/com/madar/os/ui/screens/HomeScreen.kt` | Kotlin |
| 21 | `app/src/main/java/com/madar/os/ui/screens/SectionScreens.kt` | Kotlin |
| 22 | `app/src/main/assets/tessdata/ara.traineddata` | BINARY (curl) |
| 23 | `app/src/main/assets/tessdata/eng.traineddata` | BINARY (curl) |

---

## 📄 FILES

---

### FILE 1 — `.circleci/config.yml`

```yaml
version: 2.1

orbs:
  android: circleci/android@3.1.0

executors:
  android-exec:
    docker:
      - image: cimg/android:2024.10
    resource_class: large
    environment:
      GRADLE_OPTS: "-Dorg.gradle.daemon=false -Dorg.gradle.jvmargs=-Xmx4g"

jobs:
  build-debug:
    executor: android-exec
    steps:
      - checkout
      - restore_cache:
          keys:
            - gradle-v1-{{ checksum "gradle/wrapper/gradle-wrapper.properties" }}
      - run: chmod +x gradlew
      - run:
          name: Assemble Debug APK
          command: ./gradlew assembleDebug --no-daemon --stacktrace
      - run:
          name: Verify catalog in APK
          command: |
            APK=$(find app/build/outputs/apk/debug -name '*.apk' | head -1)
            test -n "$APK" || { echo "No APK produced"; exit 1; }
            ls -lh "$APK"
            unzip -l "$APK" | grep -Ei 'assets/.*(catalog|cards|madar)' | head -20 || true
      - store_artifacts:
          path: app/build/outputs/apk/debug
      - save_cache:
          paths: [~/.gradle/caches, ~/.gradle/wrapper]
          key: gradle-v1-{{ checksum "gradle/wrapper/gradle-wrapper.properties" }}

  build-release:
    executor: android-exec
    steps:
      - checkout
      - restore_cache:
          keys:
            - gradle-v1-{{ checksum "gradle/wrapper/gradle-wrapper.properties" }}
      - run: chmod +x gradlew
      - run:
          name: Decode release keystore from CI secret
          command: |
            set -euo pipefail
            : "${ANDROID_KEYSTORE_BASE64:?ANDROID_KEYSTORE_BASE64 is required}"
            echo "$ANDROID_KEYSTORE_BASE64" | base64 -d > /tmp/release.keystore
            chmod 600 /tmp/release.keystore
      - run:
          name: Assemble Release APK
          command: |
            set -euo pipefail
            export ANDROID_KEYSTORE_PATH=/tmp/release.keystore
            ./gradlew assembleRelease --no-daemon --stacktrace
      - run:
          name: Validate APK size <= 100MB and signature
          command: |
            set -euo pipefail
            APK=$(find app/build/outputs/apk/release -name '*.apk' | head -1)
            test -n "$APK"
            SIZE=$(stat -c %s "$APK")
            echo "Release APK size: $SIZE bytes"
            [ "$SIZE" -le 100000000 ] || { echo "APK exceeds 100MB budget"; exit 1; }
            ${ANDROID_HOME}/build-tools/$(ls ${ANDROID_HOME}/build-tools | sort -V | tail -1)/apksigner verify --print-certs "$APK"
            sha256sum "$APK" | tee /tmp/apk.sha256
      - store_artifacts:
          path: app/build/outputs/apk/release
      - store_artifacts:
          path: /tmp/apk.sha256
      - run:
          name: Cleanup keystore
          command: rm -f /tmp/release.keystore
          when: always

workflows:
  version: 2
  madar:
    jobs:
      - build-debug:
          filters: { branches: { ignore: main } }
      - build-release:
          requires: [build-debug]
          context: madar-release
          filters:
            branches:
              only: [development/v0.5-complete-integration, main]
```

---

### FILE 2 — `.gitignore` (APPEND to existing)

```gitignore
# === Secrets and production signing ===
*.keystore
*.jks
*.p12
*.pfx
keystore.properties
release.keystore

# === Local env ===
.env
.env.*
!.env.example

# === Build outputs ===
build/
app/build/
*.apk
*.aab
*.ap_
*.dex

# === IDE ===
.idea/
*.iml
.DS_Store
```

---

### FILE 3 — `app/build.gradle.kts`

```kotlin
plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose") version "2.0.21"
    id("com.google.devtools.ksp") version "2.0.21-1.0.28"
}

android {
    namespace = "com.madar.os"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.madar.os"
        minSdk = 26
        targetSdk = 34
        versionCode = 5
        versionName = "0.5.0"

        ndk {
            abiFilters += listOf("arm64-v8a", "armeabi-v7a", "x86", "x86_64")
        }
    }

    signingConfigs {
        create("release") {
            val path = System.getenv("ANDROID_KEYSTORE_PATH")
            if (path != null) {
                storeFile = file(path)
                storePassword = System.getenv("ANDROID_KEYSTORE_PASSWORD")
                keyAlias = System.getenv("ANDROID_KEY_ALIAS")
                keyPassword = System.getenv("ANDROID_KEY_PASSWORD")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            signingConfig = if (System.getenv("ANDROID_KEYSTORE_PATH") != null)
                signingConfigs.getByName("release") else null
        }
        debug {
            isMinifyEnabled = false
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
    buildFeatures {
        compose = true
    }

    packaging {
        resources {
            excludes += setOf(
                "/META-INF/{AL2.0,LGPL2.1}",
                "/META-INF/DEPENDENCIES",
                "/META-INF/LICENSE*",
                "/META-INF/NOTICE*",
                "META-INF/*.kotlin_module"
            )
        }
    }

    bundle {
        language { enableSplit = false }
    }
}

dependencies {
    // Compose
    implementation(platform("androidx.compose:compose-bom:2024.10.01"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.activity:activity-compose:1.9.3")
    implementation("androidx.navigation:navigation-compose:2.8.3")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.6")

    // Room + SQLCipher
    implementation("androidx.room:room-runtime:2.6.1")
    implementation("androidx.room:room-ktx:2.6.1")
    ksp("androidx.room:room-compiler:2.6.1")
    implementation("net.zetetic:android-database-sqlcipher:4.5.4")
    implementation("androidx.sqlite:sqlite-ktx:2.4.0")

    // Security
    implementation("androidx.security:security-crypto:1.1.0-alpha06")

    // Coroutines
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.1")

    // OCR
    implementation("cz.adaptech.tesseract4android:tesseract4android:4.7.0")
    implementation("com.google.mlkit:text-recognition:16.0.1")

    // Barcode
    implementation("com.google.mlkit:barcode-scanning:17.3.0")
    implementation("androidx.camera:camera-camera2:1.4.0")
    implementation("androidx.camera:camera-lifecycle:1.4.0")
    implementation("androidx.camera:camera-view:1.4.0")

    // Network (Open Food Facts)
    implementation("com.squareup.okhttp3:okhttp:4.12.0")

    // ONNX Runtime (optional translation engine)
    implementation("com.microsoft.onnxruntime:onnxruntime-android:1.18.0")
}
```

---

### FILE 4 — `app/proguard-rules.pro`

```proguard
# SQLCipher
-keep class net.sqlcipher.** { *; }
-keep class net.zetetic.** { *; }

# Tesseract4Android
-keep class com.googlecode.tesseract.android.** { *; }

# ML Kit
-keep class com.google.mlkit.** { *; }
-keep class com.google.android.gms.internal.mlkit_vision_** { *; }

# ONNX Runtime
-keep class ai.onnxruntime.** { *; }

# ZXing
-keep class com.google.zxing.** { *; }

# OkHttp
-dontwarn okhttp3.**
-dontwarn okio.**

-keepattributes *Annotation*,InnerClasses,Signature
```

---

### FILE 5 — `app/src/main/AndroidManifest.xml`

**IMPORTANT:** This is a PATCH instruction, NOT a full file replacement.
The AI agent should open the existing `AndroidManifest.xml` and:

1. Add `android:name=".MadarApplication"` inside the `<application>` tag (if not already present).
2. Ensure these permissions exist inside `<manifest>`:
   - `android.permission.CAMERA`
   - `android.permission.INTERNET`
   - `android.permission.POST_NOTIFICATIONS`

If the existing manifest already has other permissions or activities, KEEP THEM.

Example of what the `<application>` tag should look like (add the attribute; do NOT replace other attributes):

```xml
<application
    android:name=".MadarApplication"
    android:allowBackup="false"
    android:label="MADAR OS"
    android:icon="@mipmap/ic_launcher"
    ... (keep all existing attributes) ...>
    <!-- keep all existing activities, receivers, etc. -->
</application>
```

---

### FILE 6 — `app/src/main/java/com/madar/os/MadarApplication.kt`

```kotlin
package com.madar.os

import android.app.Application
import com.madar.os.data.AppDatabase
import com.madar.os.security.SecureDatabase

class MadarApplication : Application() {
    val database: AppDatabase by lazy {
        SecureDatabase.build(this, AppDatabase::class.java, "madar.db")
    }

    override fun onCreate() {
        super.onCreate()
        SecureDatabase.init(this)
    }
}
```

---

### FILE 7 — `app/src/main/java/com/madar/os/MainActivity.kt`

```kotlin
package com.madar.os

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import com.madar.os.ui.MadarNavHost
import com.madar.os.ui.theme.MadarTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val app = application as MadarApplication
        setContent {
            MadarTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    val nav = rememberNavController()
                    MadarNavHost(navController = nav, database = app.database)
                }
            }
        }
    }
}
```

---

### FILE 8 — `app/src/main/java/com/madar/os/security/DatabaseKeyManager.kt`

```kotlin
package com.madar.os.security

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import java.security.SecureRandom
import java.util.Base64

/**
 * Manages the SQLCipher database passphrase via Android Keystore
 * (through EncryptedSharedPreferences backed by MasterKey).
 * The passphrase is a random 256-bit value generated once on first run.
 */
object DatabaseKeyManager {
    private const val PREFS = "madar_db_secrets"
    private const val KEY = "sqlcipher_key_v1"
    private const val SIZE = 32

    @Volatile private var cached: ByteArray? = null

    fun getOrCreateKey(context: Context): ByteArray {
        cached?.let { return it }
        synchronized(this) {
            cached?.let { return it }
            val prefs = buildPrefs(context)
            val existing = prefs.getString(KEY, null)
            val key = if (existing != null) {
                Base64.getDecoder().decode(existing)
            } else {
                ByteArray(SIZE).also { SecureRandom().nextBytes(it) }
                    .also {
                        prefs.edit()
                            .putString(KEY, Base64.getEncoder().encodeToString(it))
                            .apply()
                    }
            }
            cached = key
            return key
        }
    }

    private fun buildPrefs(context: Context) =
        EncryptedSharedPreferences.create(
            context,
            PREFS,
            MasterKey.Builder(context)
                .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                .build(),
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
}
```

---

### FILE 9 — `app/src/main/java/com/madar/os/security/SecureDatabase.kt`

```kotlin
package com.madar.os.security

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase
import net.sqlcipher.database.SQLiteDatabase
import net.sqlcipher.database.SupportFactory

object SecureDatabase {
    fun init(context: Context) {
        SQLiteDatabase.loadLibs(context)
    }

    fun <T : RoomDatabase> build(context: Context, klass: Class<T>, name: String): T {
        val passphrase = DatabaseKeyManager.getOrCreateKey(context)
        val factory = SupportFactory(passphrase, null, false)
        return Room.databaseBuilder(context.applicationContext, klass, name)
            .openHelperFactory(factory)
            .fallbackToDestructiveMigrationOnDowngrade()
            .build()
    }
}
```

---

### FILE 10 — `app/src/main/java/com/madar/os/data/Entities.kt`

```kotlin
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
```

---

### FILE 11 — `app/src/main/java/com/madar/os/data/Daos.kt`

```kotlin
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
```

---

### FILE 12 — `app/src/main/java/com/madar/os/data/AppDatabase.kt`

```kotlin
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
```

---

### FILE 13 — `app/src/main/java/com/madar/os/data/Repositories.kt`

```kotlin
package com.madar.os.data

import kotlinx.coroutines.flow.Flow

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
    suspend fun upsert(p: Product) = db.productDao().upsert(p)
    suspend fun logScan(s: ScanHistory) = db.scanHistoryDao().insert(s)
}
```

---

### FILE 14 — `app/src/main/java/com/madar/os/ocr/OcrEngine.kt`

```kotlin
package com.madar.os.ocr

import android.content.Context
import android.graphics.Bitmap
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import com.googlecode.tesseract.android.TessBaseAPI
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.coroutines.resume

class OcrEngine(private val context: Context) {

    private val tessDataDir = File(context.filesDir, "tessdata").apply { mkdirs() }

    suspend fun recognizeArabic(bitmap: Bitmap): String = withContext(Dispatchers.Default) {
        ensureTrainedData("ara")
        val tess = TessBaseAPI()
        try {
            tess.init(tessDataDir.parentFile!!.absolutePath, "ara")
            tess.setImage(bitmap)
            tess.utF8Text
        } finally {
            tess.recycle()
        }
    }

    suspend fun recognizeLatin(bitmap: Bitmap): String = suspendCancellableCoroutine { cont ->
        val image = InputImage.fromBitmap(bitmap, 0)
        TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
            .process(image)
            .addOnSuccessListener { cont.resume(it.text) }
            .addOnFailureListener { cont.resume("") }
    }

    suspend fun recognize(bitmap: Bitmap): String {
        val ar = recognizeArabic(bitmap)
        return if (ar.isNotBlank()) ar else recognizeLatin(bitmap)
    }

    private fun ensureTrainedData(lang: String) {
        val target = File(tessDataDir, "$lang.traineddata")
        if (target.exists()) return
        context.assets.open("tessdata/$lang.traineddata").use { inp ->
            target.outputStream().use { out -> inp.copyTo(out) }
        }
    }
}
```

---

### FILE 15 — `app/src/main/java/com/madar/os/translation/TranslationEngine.kt`

```kotlin
package com.madar.os.translation

import android.content.Context
import java.io.File

interface TranslationEngine {
    suspend fun translate(text: String, source: String, target: String): String
    fun isReady(source: String, target: String): Boolean
    fun installedPacks(): List<String>
}

/**
 * ONNX-based translation engine.
 * Models are downloaded on-demand to filesDir/models/<src>-<tgt>/
 * Required files per pack: encoder.onnx, decoder.onnx, vocab.json
 */
class OnnxTranslationEngine(private val context: Context) : TranslationEngine {

    private val modelsDir = File(context.filesDir, "models").apply { mkdirs() }

    override fun installedPacks(): List<String> =
        modelsDir.listFiles()?.filter { it.isDirectory }?.map { it.name } ?: emptyList()

    override fun isReady(source: String, target: String): Boolean {
        val dir = File(modelsDir, "$source-$target")
        return File(dir, "encoder.onnx").exists() &&
            File(dir, "decoder.onnx").exists() &&
            File(dir, "vocab.json").exists()
    }

    override suspend fun translate(text: String, source: String, target: String): String {
        if (!isReady(source, target)) return text
        // TODO: Load ONNX session + SentencePiece tokenizer for actual translation.
        // Structure is ready; actual translation requires downloading a model pack.
        return text
    }
}
```

---

### FILE 16 — `app/src/main/java/com/madar/os/products/OpenFoodFactsClient.kt`

```kotlin
package com.madar.os.products

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.util.concurrent.TimeUnit

/**
 * Open Food Facts client (ODbL 1.0 license).
 * Attribution must be displayed in the UI when product data is shown.
 */
class OpenFoodFactsClient(
    private val http: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .build()
) {
    data class Result(
        val barcode: String,
        val name: String,
        val brand: String,
        val quantity: String,
        val imageUrl: String,
        val sourceUrl: String,
        val lastUpdated: String,
        val attribution: String = "Open Food Facts — ODbL 1.0"
    )

    suspend fun fetch(barcode: String): Result? = withContext(Dispatchers.IO) {
        val url = "https://world.openfoodfacts.org/api/v2/product/$barcode.json"
        val req = Request.Builder()
            .url(url)
            .header("User-Agent", "MADAR-OS/0.5 (com.madar.os)")
            .build()
        http.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) return@withContext null
            val body = resp.body?.string() ?: return@withContext null
            val json = JSONObject(body)
            if (json.optInt("status", 0) != 1) return@withContext null
            val p = json.optJSONObject("product") ?: return@withContext null
            Result(
                barcode = barcode,
                name = p.optString("product_name", ""),
                brand = p.optString("brands", ""),
                quantity = p.optString("quantity", ""),
                imageUrl = p.optString("image_front_url", ""),
                sourceUrl = "https://world.openfoodfacts.org/product/$barcode",
                lastUpdated = json.optString("last_modified_t", "")
            )
        }
    }
}
```

---

### FILE 17 — `app/src/main/java/com/madar/os/scanner/BarcodeScanner.kt`

```kotlin
package com.madar.os.scanner

import android.graphics.Bitmap
import androidx.camera.core.ImageProxy
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.common.InputImage
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

class BarcodeScanner {
    private val scanner = BarcodeScanning.getClient()

    suspend fun scan(imageProxy: ImageProxy): String? = suspendCancellableCoroutine { cont ->
        val mediaImage = imageProxy.image
        if (mediaImage == null) {
            cont.resume(null)
            return@suspendCancellableCoroutine
        }
        val input = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)
        scanner.process(input)
            .addOnSuccessListener { barcodes ->
                val first = barcodes.firstOrNull {
                    it.format == Barcode.FORMAT_EAN_13 ||
                        it.format == Barcode.FORMAT_EAN_8 ||
                        it.format == Barcode.FORMAT_QR_CODE
                }
                cont.resume(first?.rawValue)
            }
            .addOnFailureListener { cont.resume(null) }
            .addOnCompleteListener { imageProxy.close() }
    }

    suspend fun scan(bitmap: Bitmap): String? = suspendCancellableCoroutine { cont ->
        val input = InputImage.fromBitmap(bitmap, 0)
        scanner.process(input)
            .addOnSuccessListener { barcodes -> cont.resume(barcodes.firstOrNull()?.rawValue) }
            .addOnFailureListener { cont.resume(null) }
    }
}
```

---

### FILE 18 — `app/src/main/java/com/madar/os/ui/theme/Theme.kt`

```kotlin
package com.madar.os.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Gold = Color(0xFFD4AF37)
private val DeepNavy = Color(0xFF0B1437)
private val RoyalBlue = Color(0xFF1E3A8A)
private val Cream = Color(0xFFFAF7F0)

private val LightColors = lightColorScheme(
    primary = RoyalBlue,
    secondary = Gold,
    background = Cream,
    surface = Color.White,
    onPrimary = Color.White,
    onBackground = DeepNavy,
    onSurface = DeepNavy
)

private val DarkColors = darkColorScheme(
    primary = Gold,
    secondary = Color(0xFFE8C766),
    background = DeepNavy,
    surface = Color(0xFF131D4A),
    onPrimary = DeepNavy,
    onBackground = Cream,
    onSurface = Cream
)

@Composable
fun MadarTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (isSystemInDarkTheme()) DarkColors else LightColors,
        content = content
    )
}
```

---

### FILE 19 — `app/src/main/java/com/madar/os/ui/MadarNavHost.kt`

```kotlin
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
```

---

### FILE 20 — `app/src/main/java/com/madar/os/ui/screens/HomeScreen.kt`

```kotlin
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
        topBar = { TopAppBar(title = { Text("MADAR OS 2030") }) }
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
```

---

### FILE 21 — `app/src/main/java/com/madar/os/ui/screens/SectionScreens.kt`

```kotlin
package com.madar.os.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.madar.os.data.*
import kotlinx.coroutines.launch

// ============ Amanah ============
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AmanahScreen(repo: AmanahRepository) {
    val wallets by repo.wallets().collectAsState(initial = emptyList())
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
    val tasks by repo.tasks().collectAsState(initial = emptyList())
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
    val history by repo.history().collectAsState(initial = emptyList())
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
            title = { Text("ترجمة جديدة") },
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
                            repo.addHistory(TranslationHistory(src, tgt, from, to))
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
    val inventoryItems by repo.inventory().collectAsState(initial = emptyList())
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
    val lessons by repo.lessons().collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()
    var showDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = { TopAppBar(title = { Text("مدرسة") }) },
        floatingActionButton = {
            FloatingActionButton(onClick = { showDialog = true }) {
                Icon(Icons.Default.Add, "إضافة")
            }
        }
    ) { pad ->
        LazyColumn(Modifier.padding(pad).padding(16.dp)) {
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
    val articles by repo.articles().collectAsState(initial = emptyList())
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
    val initiatives by repo.initiatives().collectAsState(initial = emptyList())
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
    val profiles by repo.profiles().collectAsState(initial = emptyList())
    val opportunities by repo.opportunities().collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()
    var tab by remember { mutableStateOf(0) }
    var showDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("صدقة مهارة") },
                bottom = {
                    TabRow(selectedTabIndex = tab) {
                        Tab(tab == 0, { tab = 0 }, text = { Text("الملفات") })
                        Tab(tab == 1, { tab = 1 }, text = { Text("الفرص") })
                    }
                }
            )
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
    val products by repo.products().collectAsState(initial = emptyList())
    val scans by repo.scans().collectAsState(initial = emptyList())

    Scaffold(
        topBar = { TopAppBar(title = { Text("بصيرة — المنتجات") }) }
    ) { pad ->
        LazyColumn(Modifier.padding(pad).padding(16.dp)) {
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
                    supportingContent = { Text(p.brand) },
                    overlineContent = { Text(p.source) }
                )
            }
        }
    }
}
```

---

## 🔢 BINARY ASSETS (download via curl)

AI agent should run these two commands from the repository root:

```bash
mkdir -p app/src/main/assets/tessdata
curl -L -o app/src/main/assets/tessdata/ara.traineddata \
  https://github.com/tesseract-ocr/tessdata_fast/raw/main/ara.traineddata
curl -L -o app/src/main/assets/tessdata/eng.traineddata \
  https://github.com/tesseract-ocr/tessdata_fast/raw/main/eng.traineddata
```

Expected sizes: `ara.traineddata` ≈ 1.4 MB, `eng.traineddata` ≈ 2.0 MB.
License: Apache 2.0 (tessdata_fast).

If the download fails, report the error — do NOT fabricate an empty file.

---

## ✅ POST-UPLOAD VERIFICATION (run after push)

The AI agent should verify and report:

```bash
# 1. Confirm all new files exist
ls -la .circleci/config.yml app/build.gradle.kts app/proguard-rules.pro
ls -la app/src/main/java/com/madar/os/security/
ls -la app/src/main/java/com/madar/os/data/
ls -la app/src/main/java/com/madar/os/ocr/
ls -la app/src/main/java/com/madar/os/translation/
ls -la app/src/main/java/com/madar/os/products/
ls -la app/src/main/java/com/madar/os/scanner/
ls -la app/src/main/java/com/madar/os/ui/
ls -la app/src/main/assets/tessdata/

# 2. Confirm 940-card content is NOT modified
ls -la app/src/main/assets/  # or wherever the 940-card file lives
git diff development/v0.5-complete-integration -- core/ scripts/ config/ | head -50

# 3. Confirm AndroidManifest still has old activities
git diff development/v0.5-complete-integration -- app/src/main/AndroidManifest.xml

# 4. Report the final commit hash
git log --oneline -1
```

---

## 🚫 DO NOT (تعليمات صارمة)

1. **DO NOT** delete any file under `core/`, `scripts/`, `config/`, `reference/`, `docs/`.
2. **DO NOT** modify `PROJECT_STATE.md`, `PROGRESS.md`, `TEST_REPORT.md` — those are maintained by the owner.
3. **DO NOT** run `git push --force` or rewrite history.
4. **DO NOT** create/modify any `keystore` file — that requires the owner's approval.
5. **DO NOT** fabricate build results, APK outputs, or test counts.
6. **DO NOT** overwrite any file listed in the manifest if it already exists — instead save as `.new`.
7. **DO NOT** touch the 940-card content file (`app/src/main/assets/` — whatever filename it has).
8. **DO NOT** change `applicationId` from `com.madar.os`.
9. **DO NOT** delete or modify `MainActivity.kt` if it already exists — save as `.new` instead.

---

## 📋 EXPECTED FINAL REPORT FROM AI AGENT

When done, report exactly this structure:

```
✅ UPLOAD REPORT

Branch: feature/v0.5-production-integration
Commit: <real hash>

Files created (21 + 2 binaries):
  .circleci/config.yml
  ... (list all)

Files that already existed (saved as .new):
  ... (list any)

Binary assets:
  app/src/main/assets/tessdata/ara.traineddata (size: X bytes)
  app/src/main/assets/tessdata/eng.traineddata (size: X bytes)

PR link: <URL>

Issues encountered:
  ... (list any errors honestly)
```

---

## 📌 KNOWN LIMITATIONS OF THIS PACKAGE

| Area | Status | Reason |
|---|---|---|
| Translation of real text | Structure only | Needs ONNX model download (~80MB) + SentencePiece tokenizer |
| RAG / local AI | Not implemented | Needs ONNX model (~700MB) + download pack infrastructure |
| Kiwix encyclopedia | Not implemented | GPLv3 prevents direct bundling; would need external ZIM file |
| 940 cards content | Not touched | Already exists in repo — preserved as-is |
| Android device tests | Not run | Requires emulator/device — CI will run after merge |
| Release APK | Not built | Requires keystore (owner approval) + CI merge |
| PDF/CSV export | Not implemented | P1 — can be added later |
| Encrypted backup | Not implemented | P1 — can be added later |
| Local notifications | Not implemented | P1 — can be added later |

**This package moves the project from "does not build" to "buildable with all P0 infrastructure ready" — nothing more, nothing less.**

---

**END OF FILE**
