package com.czone.squadly
import android.content.pm.PackageManager
import android.util.Base64
import android.util.Log
import java.security.MessageDigest
import java.security.NoSuchAlgorithmException
import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.os.Handler
import android.widget.Toast
import java.lang.Thread.sleep
import androidx.core.os.HandlerCompat.postDelayed
import com.czone.squadly.Models.User
import com.czone.squadly.api.ApiService
import com.czone.squadly.ui.main.HomeFragment
import com.czone.squadly.utils.AppState
import com.czone.squadly.utils.Utils
import com.google.gson.Gson
import com.google.gson.JsonObject
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.Disposable
import io.reactivex.schedulers.Schedulers


class SplashActivity : AppCompatActivity() {


    var disposable: Disposable? = null
    private var user: User? = null


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash_screen)

        val handler = Handler()
        val info = packageManager.getPackageInfo(
            "com.czone.squadly",
            PackageManager.GET_SIGNATURES)
        for (signature in info.signatures) {
            val md = MessageDigest.getInstance("SHA")
            md.update(signature.toByteArray())
            Log.e("KeyHash:", Base64.encodeToString(md.digest(), Base64.DEFAULT))
        }

        val user: User? = AppState.create().getUser()
        if(user?.userDetails?._id != null){
            getUpdatedUserDetails()
            appConstants()
        }
        handler.postDelayed({
            if(user?.userDetails?._id == null){
                val intent = Intent(this, MainActivity::class.java)
                startActivity(intent)
            }else{
                Utils.redirectAfterLogin(user, this)
            }

                finish()

        }, 3000)

    }


    private fun getUpdatedUserDetails() {
        val user = AppState.create().getUser();
        val getUpdatedUserDetailsRequest:MutableMap<String, Any?> = mutableMapOf(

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
        if (json["success"].asBoolean == true) {
            //Decode result to user and save in state
            val user: User? = Gson().fromJson(json, User::class.java)
            AppState.create().saveUser(user!!)


        } else if (json["success"].asBoolean == false) {
            Log.d("error", json["message"].toString());
            val duration = Toast.LENGTH_SHORT
            Toast.makeText(applicationContext, json["message"].toString(), duration)
                .show()
        }

        //ApiService.authUser = user

    }
    private fun contentError(error:String?){
        Log.e("error", error)
    }


    private fun showResult(json: JsonObject) {
        if (json["success"].asBoolean == true) {
            //Decode result to user and save in state
            val user: User? = Gson().fromJson(json, User::class.java)
            AppState.create().saveUser(user!!)


        } else if (json["success"].asBoolean == false) {
            Log.d("error", json["message"].toString());
            val duration = Toast.LENGTH_SHORT
            Toast.makeText(applicationContext, json["message"].toString(), duration)
                .show()
        }

        //ApiService.authUser = user

    }

    private fun showError(error:String?){
        Log.e("error", error)
    }

    override fun onPause() {
        super.onPause()
        disposable?.dispose()
    }
}
