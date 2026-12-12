package io.github.lockekk.blueboard

import android.app.Application
import io.github.lockekk.blueboard.common.injections.appModules
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class BlueboardApplication: Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@BlueboardApplication)
            modules(appModules)
        }
    }
}