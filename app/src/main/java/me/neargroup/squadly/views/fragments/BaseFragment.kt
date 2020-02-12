package me.neargroup.squadly.views.fragments

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import me.neargroup.squadly.MyApplication
import me.neargroup.squadly.room_db.AppDatabase
import me.neargroup.squadly.utils.Preferences
import me.neargroup.squadly.view_model.ApiVMFactory
import me.neargroup.squadly.view_model.ApiViewModel
import me.neargroup.squadly.view_model.FireStoreViewModel
import me.neargroup.squadly.view_model.FsDbVMFactory
import javax.inject.Inject

abstract class BaseFragment : Fragment() {

    //var baseViewModel: BaseViewModel?=null
    @Inject
    lateinit var apiVMFactory: ApiVMFactory
    @Inject
    lateinit var fsDbVMFactory: FsDbVMFactory
    @Inject
    lateinit var appPreferences: Preferences
    @Inject
    lateinit var appDatabase: AppDatabase

    val fireStoreViewModel: FireStoreViewModel by lazy {
        ViewModelProvider(this, fsDbVMFactory).get(FireStoreViewModel::class.java)
    }
    val apiViewModel: ApiViewModel by lazy {
        ViewModelProvider(this, apiVMFactory).get(ApiViewModel::class.java)
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        MyApplication.myApplication.appComponent.inject(this)
        super.onViewCreated(view, savedInstanceState)
        //baseViewModel = ViewModelProviders.of(this).get(BaseViewModel::class.java)
        //fireStoreViewModel = ViewModelProviders.of(this).get(FireStoreViewModel::class.java)
    }
}