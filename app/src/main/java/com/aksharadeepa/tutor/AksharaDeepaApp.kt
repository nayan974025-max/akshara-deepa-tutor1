package com.aksharadeepa.tutor

import android.app.Application
import com.aksharadeepa.tutor.data.repository.AppContainer

class AksharaDeepaApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
