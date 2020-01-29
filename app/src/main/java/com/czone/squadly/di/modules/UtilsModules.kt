package com.czone.squadly.di.modules

import android.app.Application
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.util.Log
import androidx.room.Room
import com.czone.squadly.network.ApiCallInterface
import com.czone.squadly.response_models.user_response.UserResponseModel
import com.czone.squadly.room_db.AppDatabase
import com.czone.squadly.utils.AppConstants
import com.czone.squadly.utils.AppConstants.BASE_URL
import com.czone.squadly.utils.AppConstants.USER
import com.czone.squadly.utils.Preferences
import com.czone.squadly.views.activities.pair_un_pair_screens.UnPairedActivity
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreSettings
import com.google.gson.Gson
import dagger.Module
import dagger.Provides
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.adapter.rxjava2.RxJava2CallAdapterFactory
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Singleton

@Module
class UtilsModules {


    @Singleton
    @Provides
    fun provideContext(application: Application): Context {
        return application.applicationContext
    }

    @Singleton
    @Provides
    fun providesFirestoreInstance(): FirebaseFirestore {
        val settings = FirebaseFirestoreSettings.Builder()
            .setPersistenceEnabled(true)
            .build()
        val firestoreInstance = FirebaseFirestore.getInstance()
        firestoreInstance.firestoreSettings = settings
        return firestoreInstance
    }

    @Singleton
    @Provides
    fun providesFirebaseAnalyticsInstance(context: Context): FirebaseAnalytics {
        return FirebaseAnalytics.getInstance(context)
    }

    @Singleton
    @Provides
    fun providesAppPreferences(context: Context): SharedPreferences {
        return context.getSharedPreferences(
            AppConstants.SHARED_PREF_NAME,
            Context.MODE_PRIVATE
        )
    }


    @Singleton
    @Provides
    fun providesOkHttpClient(
        application: Application,
        appPreferences: SharedPreferences
    ): OkHttpClient {
        val context = application.applicationContext
        val interceptor: HttpLoggingInterceptor = HttpLoggingInterceptor().apply {
            this.level = HttpLoggingInterceptor.Level.BODY
        }

        return OkHttpClient.Builder().apply {
            addInterceptor(interceptor)
            addInterceptor {
                val original = it.request()

                val builder = original.newBuilder()
                    .header("Content-Type", "application/json")
                    .method(original.method(), original.body())
                val json = appPreferences.getString(USER, "")
                val user = Gson().fromJson(json, UserResponseModel::class.java)
                if (user?.userDetails?._id != null && user.authentication != null) {
                    builder.header("Auth-Token", user.authentication!!.signature!!)
                        .header("User-Id", user.userDetails._id)
                    Log.e("Auth userID", user.userDetails._id)
                    Log.e("Auth sign", user.authentication!!.signature!!)
                }

                val request = builder.build()

                val response = it.proceed(request)
                val code = response.code()
                if (code == 423) {
                    appPreferences.edit().clear().apply()
                    val intent = Intent(context, UnPairedActivity::class.java)
                    intent.flags =
                        Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    context.startActivity(intent)
                }
                response
            }

        }.build()
    }


    @Singleton
    @Provides
    fun providesApiInterface(okHttpClient: OkHttpClient): ApiCallInterface {

        val retrofit = Retrofit.Builder()
            .addCallAdapterFactory(RxJava2CallAdapterFactory.create())
            .addConverterFactory(GsonConverterFactory.create())
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .build()
        return retrofit.create(ApiCallInterface::class.java)
    }

    @Singleton
    @Provides
    fun providesAppDatabase(context: Context): AppDatabase {
        Log.i("dagger", "creating database")
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java, AppConstants.SQUADLY_DB_NAME
        ).fallbackToDestructiveMigration() // clear previous data on migration
        .build()
    }

    @Singleton
    @Provides
    fun providesPreferences(
        sharedPreferences: SharedPreferences,
        apiCallInterface: ApiCallInterface
    ) = Preferences(sharedPreferences, apiCallInterface)


}