package com.example.contacts

import android.app.Application

class ContactsApp : Application() {

    lateinit var syncManager: SyncManager
        private set

    override fun onCreate() {
        super.onCreate()
        val dao = AppDatabase.get(this).contactDao()
        syncManager = SyncManager(this, dao)

        // Стартираме синхронизацията веднага при пускане на приложението.
        // Ако ИМА интернет – синхронизира сега; ако се появи по-късно – тогава.
        syncManager.start()
    }
}
