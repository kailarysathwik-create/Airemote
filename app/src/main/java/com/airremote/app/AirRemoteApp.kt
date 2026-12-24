package com.airremote.app

import android.app.Application
import com.airremote.app.core.database.AppDatabase

class AirRemoteApp : Application() {

    lateinit var database: AppDatabase
        private set

    override fun onCreate() {
        super.onCreate()
        instance = this
        database = AppDatabase.getInstance(this)
    }

    companion object {
        lateinit var instance: AirRemoteApp
            private set
    }
}
