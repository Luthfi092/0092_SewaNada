package com.example.frontend

import android.app.Application
import com.example.sewanada.data.remote.ServiceLocator

class SewaNadaApp : Application() {
    override fun onCreate() {
        super.onCreate()
        ServiceLocator.init(this)
    }
}
