package com.example

import android.app.Application
import com.example.data.local.database.HavadethDatabase
import com.example.data.local.datastore.SettingsDataStore
import com.example.data.repository.CalendarRepository

class HavadethApplication : Application() {
    val database: HavadethDatabase by lazy { HavadethDatabase.getInstance(this) }
    val settingsDataStore: SettingsDataStore by lazy { SettingsDataStore(this) }
    val repository: CalendarRepository by lazy { CalendarRepository(database, settingsDataStore) }
}
