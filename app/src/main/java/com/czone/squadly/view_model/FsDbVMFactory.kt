package com.czone.squadly.view_model

import androidx.annotation.NonNull
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.czone.squadly.room_db.AppDatabase
import com.czone.squadly.room_db.daos.ChatsDao
import com.czone.squadly.room_db.daos.MessagesDao
import com.google.firebase.firestore.FirebaseFirestore
import javax.inject.Inject

@Suppress("UNCHECKED_CAST")
class FsDbVMFactory @Inject constructor(
    private val fireStoreInstance: FirebaseFirestore,
    private val appDatabase: AppDatabase
) :
    ViewModelProvider.Factory {
    @NonNull
    override fun <T : ViewModel?> create(@NonNull modelClass: Class<T>): T {
        return FireStoreViewModel(fireStoreInstance,appDatabase) as T
    }
}