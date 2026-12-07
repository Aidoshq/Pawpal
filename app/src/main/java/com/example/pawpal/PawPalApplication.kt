package com.example.pawpal

import android.app.Application
import com.example.pawpal.di.appModule
import com.example.pawpal.di.databaseModule
import com.example.pawpal.di.firebaseModule
import com.example.pawpal.di.networkModule
import org.koin.core.context.startKoin
import org.koin.android.ext.koin.androidContext
import org.koin.android.ext.koin.androidLogger

class PawPalApplication : Application() {

    override fun onCreate() {
        super.onCreate()

        startKoin {
            androidLogger()
            androidContext(this@PawPalApplication)

            modules(
                firebaseModule,
                networkModule,
                databaseModule,
                appModule
            )
        }
    }
}