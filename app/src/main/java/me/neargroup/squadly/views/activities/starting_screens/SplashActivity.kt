package me.neargroup.squadly.views.activities.starting_screens

import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.util.Base64
import android.util.Log
import java.security.MessageDigest
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import me.neargroup.squadly.response_models.user_response.UserResponseModel
import me.neargroup.squadly.R
import me.neargroup.squadly.utils.AppConstants.IS_MATCH_ID
import me.neargroup.squadly.utils.AppConstants.NO_MATCH_ID
import me.neargroup.squadly.utils.Utils
import me.neargroup.squadly.views.activities.BaseActivity

@Suppress("DEPRECATION")
class SplashActivity : BaseActivity() {


    @SuppressLint("PackageManagerGetSignatures")
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash_screen)
        //handlingResponse()
        val handler = Handler()
        // key hash code is available here
       // CURRENT_TIME = System.currentTimeMillis().toString()
        val info =
            packageManager.getPackageInfo(
                applicationContext.packageName,
                PackageManager.GET_SIGNATURES
            )
        if(intent.getStringExtra("match_id")!=null)
            appPreferences.saveState(IS_MATCH_ID,intent.getStringExtra("match_id")!!)
        else appPreferences.saveState(IS_MATCH_ID,NO_MATCH_ID)

        for (signature in info.signatures) {
            val md = MessageDigest.getInstance("SHA")
            md.update(signature.toByteArray())
            Log.e("KeyHash:", Base64.encodeToString(md.digest(), Base64.DEFAULT))
        }

        val user: UserResponseModel? = appPreferences.getUser()
        if (user?.userDetails?._id != null) {
            getUserDetailsFromBase()
            //appConstants()
            handler.postDelayed({
                if (!isFinishing) {
                    Utils.redirectAfterLogin(user, this)
                    finish()
                }
            }, 4000)
        } else {
            handler.postDelayed({
                //if (!ApiService.unpaired) {
                if (user?.userDetails?._id == null) {
                    val intent = Intent(this, MainActivity::class.java)
                    startActivity(intent)
                    finish()
                } /*else {
                        Utils.redirectAfterLogin(user, this)
                    }
                    finish()*/
                //  }

            }, 2000)
        }


    }

    /*private fun handlingResponse() {
        dummyViewModel?.getResponse()?.observe(this, Observer { response ->
            if (response.success) showResult(response.data!!)
            else if (response.error) showError(response.errorMessage)
        })
    }*/

    /*private fun getUpdatedUserDetails(userId: String) {
        val requestId: MutableMap<String, Any?> = mutableMapOf(
            "_id" to userId
        )
        //dummyViewModel?.getUpdatedDetails(requestId)
        *//*disposable =
            ApiService.instance.getUpdatedUserDetails(getUpdatedUserDetailsRequest)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(
                    { result -> showResult(result) },
                    { error -> showError(error.message) }
                )*//*
    }*/

    /* private fun appConstants() {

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
     }*/


    /* private fun showResult(json: JsonObject) {
         if (json["success"].asBoolean) {
             //Decode result to user and save in state
             val user: UserResponseModel? = Gson().fromJson(json, UserResponseModel::class.java)
             appPreferences.saveUser(user!!)
         } else if (!json["success"].asBoolean) {
             Log.d("error", json["message"].toString())
             Toast.makeText(this, json["message"].toString(), Toast.LENGTH_LONG).show()
         }
        // Utils.redirectAfterLogin(appPreferences.getUser()!!, this)
         //ApiService.authUser = user
     }*/


    override fun onDestroy() {
        super.onDestroy()
        apiViewModel.clearDisposables()
    }
}
