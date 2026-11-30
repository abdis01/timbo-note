package com.timbo.note

import android.app.Application
import com.timbo.note.domain.util.LocalProfileRepository
import com.timbo.note.domain.util.SettingsRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class TimboApplication : Application() {

    // Dependency injection container. Kept as simple manual DI so the project
    // stays easy to read and build without annotation processors beyond Room.
    lateinit var profileRepository: LocalProfileRepository

    lateinit var database: com.timbo.note.data.local.TimboDatabase
    lateinit var folderManager: com.timbo.note.domain.util.FolderManager
    lateinit var folderRepository: com.timbo.note.domain.repository.FolderRepository
    lateinit var timboRepository: com.timbo.note.domain.repository.TimboRepository
    lateinit var contentBlockRepository: com.timbo.note.domain.repository.ContentBlockRepository
    lateinit var alarmScheduler: com.timbo.note.domain.alarm.AlarmScheduler
    lateinit var settingsRepository: SettingsRepository
    lateinit var timboAIService: com.timbo.note.data.network.TimboAIService
    lateinit var aiCommandExecutor: com.timbo.note.domain.ai.AICommandExecutor
    lateinit var aiChatRepository: com.timbo.note.data.repository.AIChatRepository

    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    override fun onCreate() {
        super.onCreate()

        com.timbo.note.domain.alarm.NotificationHelper.createNotificationChannel(this)

        profileRepository = LocalProfileRepository(applicationContext)

        database = androidx.room.Room.databaseBuilder(
            applicationContext,
            com.timbo.note.data.local.TimboDatabase::class.java,
            "timbo_db"
        ).addMigrations(com.timbo.note.data.local.TimboDatabase.MIGRATION_1_2)
            .build()

        folderManager = com.timbo.note.domain.util.FolderManager(database.folderDao())
        folderRepository = com.timbo.note.data.repository.FolderRepositoryImpl(database.folderDao(), folderManager)
        timboRepository = com.timbo.note.data.repository.TimboRepositoryImpl(database.timboDao(), database.contentBlockDao(), database.checklistItemDao())
        contentBlockRepository = com.timbo.note.data.repository.ContentBlockRepositoryImpl(database.contentBlockDao(), database.checklistItemDao())
        alarmScheduler = com.timbo.note.domain.alarm.AlarmScheduler(applicationContext)
        settingsRepository = SettingsRepository(applicationContext)

        val okHttpClient = okhttp3.OkHttpClient.Builder()
            .connectTimeout(60, java.util.concurrent.TimeUnit.SECONDS)
            .readTimeout(60, java.util.concurrent.TimeUnit.SECONDS)
            .writeTimeout(60, java.util.concurrent.TimeUnit.SECONDS)
            .build()

        val baseUrl = BuildConfig.AI_PROXY_URL.let {
            if (it.endsWith("/")) it else "$it/"
        }

        val gson = com.google.gson.Gson()

        val retrofit = retrofit2.Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(okHttpClient)
            .addConverterFactory(retrofit2.converter.gson.GsonConverterFactory.create(gson))
            .build()

        val groqApiService = retrofit.create(com.timbo.note.data.network.GroqApiService::class.java)
        timboAIService = com.timbo.note.data.network.TimboAIServiceImpl(groqApiService, gson)
        aiCommandExecutor = com.timbo.note.domain.ai.AICommandExecutor(timboRepository, contentBlockRepository, folderRepository, alarmScheduler)
        aiChatRepository = com.timbo.note.data.repository.AIChatRepository(
            timboAIService,
            database.chatMessageDao(),
            database.timboDao(),
            database.contentBlockDao(),
            database.checklistItemDao(),
            aiCommandExecutor,
            profileRepository
        )

        val widgetWorkRequest = androidx.work.PeriodicWorkRequestBuilder<com.timbo.note.ui.widget.WidgetUpdateWorker>(30, java.util.concurrent.TimeUnit.MINUTES).build()
        androidx.work.WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            "widget_update",
            androidx.work.ExistingPeriodicWorkPolicy.KEEP,
            widgetWorkRequest
        )

        applicationScope.launch {
            settingsRepository.shakeToCaptureEnabled.collect { shakeEnabled ->
                val intent = android.content.Intent(this@TimboApplication, com.timbo.note.domain.alarm.ShakeService::class.java)
                if (shakeEnabled) {
                    if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                        try {
                            startForegroundService(intent)
                        } catch (e: Exception) {
                            android.util.Log.w("TimboApp", "Failed to start shake foreground service", e)
                        }
                    } else {
                        startService(intent)
                    }
                } else {
                    stopService(intent)
                }
            }
        }
    }
}
