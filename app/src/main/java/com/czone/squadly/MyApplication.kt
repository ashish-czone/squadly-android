package com.czone.squadly

import android.app.Application
import android.content.Context
import androidx.emoji.bundled.BundledEmojiCompatConfig
import androidx.emoji.text.EmojiCompat
import com.czone.squadly.di.components.AppComponent
import com.czone.squadly.di.components.DaggerAppComponent
import com.czone.squadly.di.modules.AppModule
import com.czone.squadly.di.modules.UtilsModules
import com.vanniktech.emoji.EmojiManager
import com.vanniktech.emoji.google.GoogleEmojiProvider

class MyApplication : Application() {

    companion object {

        lateinit var myApplication: MyApplication

        fun applicationContext(): Context {
            return myApplication.applicationContext
        }

    }

    lateinit var appComponent:AppComponent

    override fun onCreate() {
        super.onCreate()
        myApplication = this
        appComponent = DaggerAppComponent.builder()
            .appModule(AppModule(this))
            .utilsModules(UtilsModules())
            .build()

        val config = BundledEmojiCompatConfig(applicationContext)
        EmojiCompat.init(config)
        EmojiManager.install(GoogleEmojiProvider())
    }


}