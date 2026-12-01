package com.electromind.ai

import android.app.Application
import com.electromind.ai.data.ElectroMindDatabase
import com.electromind.ai.data.SettingsRepository
import com.electromind.ai.llm.LocalLlmManager

class ElectroMindApp : Application() {
    lateinit var database: ElectroMindDatabase
        private set
    lateinit var settingsRepository: SettingsRepository
        private set
    lateinit var llmManager: LocalLlmManager
        private set

    override fun onCreate() {
        super.onCreate()
        database = ElectroMindDatabase(this)
        settingsRepository = SettingsRepository(this)
        settingsRepository.applyPersistedLocaleOnStartup()
        llmManager = LocalLlmManager(this)
    }
}
