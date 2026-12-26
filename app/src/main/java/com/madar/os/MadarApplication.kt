package com.madar.os

import android.app.Application
import android.util.Log
import com.madar.os.data.AppDatabase
import com.madar.os.security.SecureDatabase

class MadarApplication : Application() {
    val database: AppDatabase by lazy {
        // Legacy LocalStore owns madar.db. Never open it with SQLCipher/Room.
        // Consumers must open this separate database off the UI thread.
        SecureDatabase.init(this)
        SecureDatabase.build(this, AppDatabase::class.java, "madar-room.db").also { db ->
            try {
                db.openHelper.writableDatabase
            } catch (e: IllegalStateException) {
                Log.e("MadarApp", "DB mismatch / downgrade blocked — refusing to delete data", e)
                db.close()
                throw e
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
    }
}
