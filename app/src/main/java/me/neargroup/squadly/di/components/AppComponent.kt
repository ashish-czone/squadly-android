package me.neargroup.squadly.di.components

import me.neargroup.squadly.di.modules.AppModule
import me.neargroup.squadly.di.modules.UtilsModules
import me.neargroup.squadly.utils.Preferences
import me.neargroup.squadly.views.activities.BaseActivity
import me.neargroup.squadly.views.fragments.BaseFragment
import dagger.Component
import javax.inject.Singleton

@Singleton
@Component(modules = [AppModule::class, UtilsModules::class])
interface AppComponent {

    fun inject(baseActivity: BaseActivity)

    fun inject(baseFragment: BaseFragment)

    fun getPreferences():Preferences

}