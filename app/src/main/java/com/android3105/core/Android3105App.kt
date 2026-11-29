package com.android3105.core

import android.app.Application
import android.content.Context
import androidx.room.Room
import com.android3105.data.database.AppDatabase

class Android3105App : Application() {

    companion object {
        private var INSTANCE: Android3105App? = null
        fun getInstance(): Android3105App = INSTANCE!!
    }

    private var _database: AppDatabase? = null
    private var _rootShell: RootShell? = null

    override fun onCreate() {
        super.onCreate()
        INSTANCE = this
    }

    val database: AppDatabase
        get() {
            if (_database == null) {
                _database = Room.databaseBuilder(
                    this,
                    AppDatabase::class.java,
                    "android3105.db"
                ).fallbackToDestructiveMigration().build()
            }
            return _database!!
        }

    val rootShell: RootShell
        get() {
            if (_rootShell == null) {
                _rootShell = RootShell()
            }
            return _rootShell!!
        }

    fun isRootAvailable(): Boolean = rootShell.isAvailable()
    fun isMagiskInstalled(): Boolean = rootShell.isMagiskInstalled()
}