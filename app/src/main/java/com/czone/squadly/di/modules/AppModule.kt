package com.czone.squadly.di.modules

import android.app.Application
import android.content.Context
import dagger.Module
import dagger.Provides
import javax.inject.Inject
import javax.inject.Singleton


@Module
class AppModule (private val application: Application) {

    @Singleton
    @Provides
    fun providesApplication() = application

}