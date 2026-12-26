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
        cached?.let { return it.copyOf() }
        synchronized(this) {
            cached?.let { return it.copyOf() }
            val prefs = buildPrefs(context)
            val existing = prefs.getString(KEY, null)
            val key = if (existing != null) {
                Base64.getDecoder().decode(existing).also { check(it.size == SIZE) }
            } else {
                ByteArray(SIZE).also {
                    check(!context.getDatabasePath("madar-room.db").exists()) { "Database key missing; refusing to replace it" }
                    SecureRandom().nextBytes(it)
                }
                    .also {
                        check(prefs.edit()
                            .putString(KEY, Base64.getEncoder().encodeToString(it))
                            .commit()) { "Could not persist database key" }
                    }
            }
            cached = key
            return key.copyOf()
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
