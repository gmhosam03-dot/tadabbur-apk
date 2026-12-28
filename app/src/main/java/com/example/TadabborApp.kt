package com.example

import android.app.Application
import android.content.Context
import androidx.room.Room
import com.example.audio.QuranAudioPlayer
import com.example.data.local.TadabborDatabase
import com.example.data.local.UserPreferencesRepository
import com.example.data.repository.QuranRepository
import com.example.notifications.NotificationScheduler

class AppContainer(context: Context) {
    val database: TadabborDatabase = Room.databaseBuilder(
        context.applicationContext,
        TadabborDatabase::class.java,
        "tadabbor_db"
    ).fallbackToDestructiveMigration(dropAllTables = true).build()

    val preferencesRepository = UserPreferencesRepository(context.applicationContext)

    val quranRepository = QuranRepository(
        context = context.applicationContext,
        favoriteAyahDao = database.favoriteAyahDao(),
        ayahNoteDao = database.ayahNoteDao(),
        azkarProgressDao = database.azkarProgressDao(),
        dailyCounterDao = database.dailyCounterDao(),
        khatmaDao = database.khatmaDao(),
        ramadanFastDao = database.ramadanFastDao()
    )

    val audioPlayer = QuranAudioPlayer()
}

class TadabborApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        NotificationScheduler.ensureChannels(this)
        container = AppContainer(this)
    }
}
