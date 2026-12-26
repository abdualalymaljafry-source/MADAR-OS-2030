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
