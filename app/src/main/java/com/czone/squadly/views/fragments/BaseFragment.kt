package com.czone.squadly.views.fragments

import android.os.Bundle
import android.view.View
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProviders
import com.czone.squadly.view_model.BaseViewModel
import com.czone.squadly.view_model.DatabaseViewModel
import com.czone.squadly.view_model.FirestoreViewModel

abstract class BaseFragment: Fragment() {

    var baseViewModel: BaseViewModel?=null
    var fireStoreViewModel: FirestoreViewModel?=null
    var databaseViewModel:DatabaseViewModel?=null


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        baseViewModel = ViewModelProviders.of(this).get(BaseViewModel::class.java)
        fireStoreViewModel = ViewModelProviders.of(this).get(FirestoreViewModel::class.java)
        databaseViewModel = ViewModelProviders.of(this).get(DatabaseViewModel::class.java)
    }
}