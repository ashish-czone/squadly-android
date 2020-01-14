package com.czone.squadly.view.activities.unpaired_screen

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.lifecycle.Observer
import com.czone.squadly.models.User
import com.czone.squadly.R
import com.czone.squadly.api.ApiService
import com.czone.squadly.utils.AppPreferences
import com.czone.squadly.utils.Utils
import com.czone.squadly.view.activities.BaseActivity
import com.facebook.CallbackManager
import com.facebook.FacebookCallback
import com.facebook.FacebookException
import com.facebook.GraphRequest
import com.facebook.login.LoginManager
import com.facebook.login.LoginResult
import com.google.android.gms.tasks.OnCompleteListener
import com.google.firebase.iid.FirebaseInstanceId
import com.google.gson.Gson
import com.google.gson.JsonObject
import kotlinx.android.synthetic.main.activity_unpaired.*
import org.json.JSONObject
import java.util.*

class UnPairedActivity : BaseActivity() {

    
    private var callbackManager: CallbackManager? = null


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_unpaired)
        handlingFireStoreUpdate(this@UnPairedActivity)
        handlingResponse()
        Utils.makeLinks(
            no_spam,
            Pair("Why only FB Login?", View.OnClickListener {
                Utils.showCustomDialog(
                    this,
                    "Why only Facebook Login?",
                    "Using Facebook login, we ensure that all users in a squad are genuine. We also fetch photos," +
                            " and basic details to create your profile. \n\nWe will never write on your wall!"
                )
            })
        )
        
        fb_login_btn.setOnClickListener {
             LoginManager.getInstance().logInWithReadPermissions(this, listOf("public_profile", "email"))

        }

        /*have_invite_btn = findViewById(R.id.have_invite_btn)
        have_invite_btn.setOnClickListener {
            startActivity(Intent(this, EnterInviteCodeActivity::class.java))
        }

        help_btn_unpaired = findViewById(R.id.help_btn_unpaired)
        help_btn_unpaired.setOnClickListener {
            Utils.showCustomDialog(this, "What is Invite Code?", "Every person gets a unique invite code which can be used to add their partner in the profile. " +
                    "\n\nIf you don’t have a invite code, then Log in with facebook.")
        }*/


    //loginBtn.setReadPermissions(Arrays.asList(EMAIL))
    callbackManager = CallbackManager.Factory.create()
    //FB LOGIN
    LoginManager.getInstance().registerCallback(callbackManager, object :
        FacebookCallback<LoginResult> {
        override fun onSuccess(loginResult: LoginResult) {
            Log.d("FBLOGIN", loginResult.accessToken.token.toString())
            Log.d("FBLOGIN", loginResult.recentlyDeniedPermissions.toString())
            Log.d("FBLOGIN", loginResult.recentlyGrantedPermissions.toString())


            val request = GraphRequest.newMeRequest(loginResult.accessToken) { responseObject, _ ->
                try {
                    //here is the data that you want
                    Log.d("FBLOGIN_JSON_RES", responseObject.toString())

                    if (responseObject.has("id")) {
                        // handleSignInResultFacebook(responseObject)
                        login(responseObject)
                    } else {
                        Log.e("FBLOGIN_FAILD", responseObject.toString())
                    }

                } catch (e: Exception) {
                    e.printStackTrace()
                    //dismissDialogLogin()
                }
            }

            val parameters = Bundle()
            parameters.putString("fields", "name,email,id,picture.type(large),gender,age_range")
            request.parameters = parameters
            request.executeAsync()

        }

        override fun onCancel() {
            Log.e("FBLOGIN_FAILD", "Cancel")
        }

        override fun onError(error: FacebookException) {
            Log.e("FBLOGIN_FAILD", "ERROR", error)
        }
    })
}

    private fun handlingResponse() {
        baseViewModel?.getResponse()?.observe(this, Observer { response ->
            baseViewModel?.hideProgressDialog()
            if (response.success) showResult(response.data!!)
            else if (response.error) showError(response.errorMessage!!)
        })
    }

    private fun login(fbUser: JSONObject) {
        
        val loginRequest:MutableMap<String, Any?> = mutableMapOf(
            "name" to fbUser["name"],
            "profile_pic" to ((fbUser["picture"] as JSONObject)["data"] as JSONObject)["url"],
            "_id" to fbUser["id"],
            "user_type" to "android",
            "locale" to "en",
            "invite_code" to "",
            "login_type" to "facebook"
        )

        if(fbUser.optString("gender") != ""){
            loginRequest["gender"] = fbUser.optString("gender").toUpperCase(Locale.UK)
        }
        if(fbUser.optString("email") != ""){
            loginRequest["emailId"] = fbUser.optString("email")
        }

        baseViewModel?.login(loginRequest)

        /*disposable =
            ApiService.instance.login(loginRequest)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(
                    { result -> showResult(result) },
                    { error -> showError(error.message!!) }
                )*/
    }

    override fun onDestroy() {
        super.onDestroy()
        baseViewModel?.clearDisposables()
    }


    private fun showResult(json: JsonObject) {
        if (json["success"].asBoolean) {
            val user: User? = Gson().fromJson(json, User::class.java)
            AppPreferences.saveUser(user!!)
            //fireStoreViewModel?.registerWithFireStore(user.userDetails._id)
            FirebaseInstanceId.getInstance().instanceId
                .addOnCompleteListener(OnCompleteListener { task ->
                    if (!task.isSuccessful) {
                        Log.w("LoginActivity", "getInstanceId failed", task.exception)
                        return@OnCompleteListener
                    }

                    // Get new Instance ID token
                    val token = task.result?.token
                    if (token != null) {
                        baseViewModel?.sendFCMTokenToServer(token)
                    }


                })

            ApiService.unpaired = false
            Utils.redirectAfterLogin(user, this)

            Log.d("info", user.toString())
        } else {
            LoginManager.getInstance().logOut()
            Toast.makeText(applicationContext, json["message"].toString(), Toast.LENGTH_SHORT)
                .show()
        }
    }

    private fun showError(error:String){
        Log.e("error", error)
        Toast.makeText(applicationContext, error, Toast.LENGTH_SHORT)
            .show()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        callbackManager?.onActivityResult(requestCode, resultCode, data)
        super.onActivityResult(requestCode, resultCode, data)
    }


}
