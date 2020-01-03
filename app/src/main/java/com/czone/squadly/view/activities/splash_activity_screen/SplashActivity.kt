package com.czone.squadly.view.activities.splash_activity_screen

import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.util.Base64
import android.util.Log
import java.security.MessageDigest
import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.os.Handler
import com.czone.squadly.Models.User
import com.czone.squadly.R
import com.czone.squadly.api.ApiService
import com.czone.squadly.utils.AppPreferences
import com.czone.squadly.view.activities.main_activity.MainActivity
import com.czone.squadly.utils.AppState
import com.czone.squadly.utils.Utils
import com.google.gson.Gson
import com.google.gson.JsonObject
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.Disposable
import io.reactivex.schedulers.Schedulers


@Suppress("DEPRECATION")
class SplashActivity : AppCompatActivity() {


    var disposable: Disposable? = null
    private var user: User? = null

    @SuppressLint("PackageManagerGetSignatures")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash_screen)

        val handler = Handler()
        // key hash code is available here
        val info =
            packageManager.getPackageInfo(
                applicationContext.packageName,
                PackageManager.GET_SIGNATURES
            )

        for (signature in info.signatures) {
            val md = MessageDigest.getInstance("SHA")
            md.update(signature.toByteArray())
            Log.e("KeyHash:", Base64.encodeToString(md.digest(), Base64.DEFAULT))
        }

        val user: User? = AppState.create().getUser()
        if (user?.userDetails?._id != null) {
            getUpdatedUserDetails()
            appConstants()
        }
        handler.postDelayed({
            if (!ApiService.unpaired) {
                if (user?.userDetails?._id == null) {
                    val intent = Intent(this, MainActivity::class.java)
                    startActivity(intent)
                } else {
                    Utils.redirectAfterLogin(user, this)
                }

                finish()
            }


        }, 3000)

    }


    private fun getUpdatedUserDetails() {
        val user = AppPreferences.getUser()
        val getUpdatedUserDetailsRequest: MutableMap<String, Any?> = mutableMapOf(
            "_id" to user?.userDetails?._id
        )

        disposable =
            ApiService.instance.getUpdatedUserDetails(getUpdatedUserDetailsRequest)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(
                    { result -> showResult(result) },
                    { error -> showError(error.message) }
                )
    }

    private fun appConstants() {

        disposable =
            ApiService.instance.appConstants()
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(
                    { result -> contentResult(result) },
                    { error -> contentError(error.message) }
                )
    }

    private fun contentResult(json: JsonObject) {
        if (json["success"].asBoolean) {
            //Decode result to user and save in state
            Log.d("success", json["message"].toString())
        } else if (!json["success"].asBoolean) {
            Log.d("error", json["message"].toString())

        }
        //ApiService.authUser = user
    }

    private fun contentError(error: String?) {
        Log.e("error", error)
    }


    private fun showResult(json: JsonObject) {
        if (json["success"].asBoolean) {
            //Decode result to user and save in state
            val user: User? = Gson().fromJson(json, User::class.java)
            AppPreferences.saveUser(user!!)

        } else if (!json["success"].asBoolean) {
            Log.d("error", json["message"].toString())
        }
        //ApiService.authUser = user
    }

    private fun showError(error: String?) {
        Log.e("error", error)
    }

    override fun onPause() {
        super.onPause()
        disposable?.dispose()
    }
}
