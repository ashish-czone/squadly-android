package com.czone.squadly.di.components

import androidx.fragment.app.DialogFragment
import com.czone.squadly.di.modules.AppModule
import com.czone.squadly.di.modules.UtilsModules
import com.czone.squadly.utils.Preferences
import com.czone.squadly.views.activities.BaseActivity
import com.czone.squadly.views.fragments.BaseFragment
import dagger.Component
import javax.inject.Singleton

@Singleton
@Component(modules = [AppModule::class, UtilsModules::class])
interface AppComponent {

    fun inject(baseActivity: BaseActivity)

    fun inject(baseFragment: BaseFragment)

    fun inject(dialogFragment: DialogFragment)

    fun getPreferences():Preferences

}