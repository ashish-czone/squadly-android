package com.czone.squadly.views.fragments

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProviders
import com.czone.squadly.MyApplication
import com.czone.squadly.room_db.AppDatabase
import com.czone.squadly.utils.Preferences
import com.czone.squadly.view_model.*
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