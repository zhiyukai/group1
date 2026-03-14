package com.ai.group1.base

import android.app.Application
import com.ai.group1.utils.AppUtil

class MainApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        AppUtil.setContext(this)
    }
}