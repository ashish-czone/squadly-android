package me.neargroup.squadly.view_model

import androidx.annotation.NonNull
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import me.neargroup.squadly.room_db.AppDatabase
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.firestore.FirebaseFirestore
import javax.inject.Inject

@Suppress("UNCHECKED_CAST")
class FsDbVMFactory @Inject constructor(
    private val fireStoreInstance: FirebaseFirestore,
    private val appDatabase: AppDatabase,
    private val firebaseAnalytics: FirebaseAnalytics
) :
    ViewModelProvider.Factory {
    @NonNull
    override fun <T : ViewModel?> create(@NonNull modelClass: Class<T>): T {
        return FireStoreViewModel(fireStoreInstance, appDatabase, firebaseAnalytics) as T
    }
}