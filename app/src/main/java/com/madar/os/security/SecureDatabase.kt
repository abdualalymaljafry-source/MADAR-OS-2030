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
        require(name == "madar-room.db") { "Room must never open the legacy LocalStore database" }
        val passphrase = DatabaseKeyManager.getOrCreateKey(context)
        val factory = SupportFactory(passphrase, null, false)
        return Room.databaseBuilder(context.applicationContext, klass, name)
            .openHelperFactory(factory)
            // No destructive fallback: explicit migrations only.
            .build()
    }
}
