package com.czone.squadly.view_model

import androidx.annotation.NonNull
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.czone.squadly.network.ApiCallInterface
import com.czone.squadly.utils.Preferences
import javax.inject.Inject


@Suppress("UNCHECKED_CAST")
class ApiVMFactory @Inject constructor(private val apiCallInterface:ApiCallInterface, private val appPreferences: Preferences) :
    ViewModelProvider.Factory {

    @NonNull
    override fun <T : ViewModel?> create(@NonNull modelClass: Class<T>): T {
        return ApiViewModel(apiCallInterface,appPreferences) as T
    }

}