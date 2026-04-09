package com.vdevitor.musichero

import android.app.Application
import com.vdevitor.musichero.di.appModules
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger
import org.koin.core.context.startKoin

class MusicHeroApplication : Application() {

    override fun onCreate() {
        super.onCreate()

        startKoin {
            androidContext(this@MusicHeroApplication)
            if (BuildConfig.DEBUG) {
                androidLogger()
            }
            modules(appModules)
        }
    }
}
