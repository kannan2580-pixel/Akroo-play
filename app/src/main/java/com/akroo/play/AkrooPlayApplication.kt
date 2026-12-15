package com.akroo.play

import android.app.Application
import com.akroo.play.data.repository.MomentsRepository
import com.akroo.play.data.repository.PreferencesManager
import com.akroo.play.data.repository.SmartPlayRepository

class AkrooPlayApplication : Application() {

    lateinit var preferencesManager: PreferencesManager
        private set

    lateinit var momentsRepository: MomentsRepository
        private set

    lateinit var smartPlayRepository: SmartPlayRepository
        private set

    override fun onCreate() {
        super.onCreate()
        instance = this
        preferencesManager = PreferencesManager(this)
        momentsRepository = MomentsRepository(this)
        smartPlayRepository = SmartPlayRepository(this)
    }

    companion object {
        lateinit var instance: AkrooPlayApplication
            private set
    }
}
