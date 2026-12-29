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
    private val appContext = context.applicationContext

    val database: TadabborDatabase by lazy {
        Room.databaseBuilder(
            appContext,
            TadabborDatabase::class.java,
            "tadabbor_db"
        ).fallbackToDestructiveMigration(dropAllTables = true).build()
    }

    val preferencesRepository: UserPreferencesRepository by lazy {
        UserPreferencesRepository(appContext)
    }

    val quranRepository: QuranRepository by lazy {
        QuranRepository(
            context = appContext,
            favoriteAyahDao = database.favoriteAyahDao(),
            ayahNoteDao = database.ayahNoteDao(),
            azkarProgressDao = database.azkarProgressDao(),
            dailyCounterDao = database.dailyCounterDao(),
            khatmaDao = database.khatmaDao(),
            ramadanFastDao = database.ramadanFastDao()
        )
    }

    val audioPlayer: QuranAudioPlayer by lazy {
        QuranAudioPlayer(context = appContext, repository = quranRepository)
    }
}

class TadabborApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        // Ensure notification channels off the critical first-frame path
        Thread { NotificationScheduler.ensureChannels(this) }.start()
    }
}
