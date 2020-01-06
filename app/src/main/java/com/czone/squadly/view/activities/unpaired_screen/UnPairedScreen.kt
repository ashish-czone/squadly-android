package com.czone.squadly.view.activities.unpaired_screen

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.Toast
import com.czone.squadly.models.User
import com.czone.squadly.R
import com.czone.squadly.api.ApiService
import com.czone.squadly.view.activities.enter_invite_code.EnterInviteCodeActivity
import com.czone.squadly.utils.AppState
import com.czone.squadly.utils.Utils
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
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.Disposable
import io.reactivex.schedulers.Schedulers
import kotlinx.android.synthetic.main.activity_unpaired.*
import org.json.JSONObject
import java.util.*

class UnPairedScreen : AppCompatActivity() {


    private lateinit var have_invite_btn: Button;
    private lateinit var fb_login_btn: Button;
    private lateinit var help_btn_unpaired: Button;
    private var callbackManager: CallbackManager? = null
    private val EMAIL = "email"
    var disposable: Disposable? = null
    var user: User? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_unpaired)


        fb_login_btn = findViewById(R.id.fb_login_btn)
        fb_login_btn.setOnClickListener {
             LoginManager.getInstance().logInWithReadPermissions(this, Arrays.asList("public_profile", "email"));

        }

        have_invite_btn = findViewById(R.id.have_invite_btn)
        have_invite_btn.setOnClickListener {
            startActivity(Intent(this, EnterInviteCodeActivity::class.java))
        }

        help_btn_unpaired = findViewById(R.id.help_btn_unpaired)
        help_btn_unpaired.setOnClickListener {
            Utils.showCustomDialog(this, "What is Invite Code?", "Every person gets a unique invite code which can be used to add their partner in the profile. " +
                    "\n\nIf you don’t have a invite code, then Log in with facebook.");
        }


    //loginBtn.setReadPermissions(Arrays.asList(EMAIL));
    callbackManager = CallbackManager.Factory.create();
    //FB LOGIN
    LoginManager.getInstance().registerCallback(callbackManager, object :
        FacebookCallback<LoginResult> {
        override fun onSuccess(loginResult: LoginResult) {
            Log.d("FBLOGIN", loginResult.accessToken.token.toString())
            Log.d("FBLOGIN", loginResult.recentlyDeniedPermissions.toString())
            Log.d("FBLOGIN", loginResult.recentlyGrantedPermissions.toString())


            val request = GraphRequest.newMeRequest(loginResult.accessToken) { `object`, response ->
                try {
                    //here is the data that you want
                    Log.d("FBLOGIN_JSON_RES", `object`.toString())

                    if (`object`.has("id")) {
                        // handleSignInResultFacebook(`object`)
                        login(`object`)
                    } else {
                        Log.e("FBLOGIN_FAILD", `object`.toString())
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

    private fun login(fbUser: JSONObject) {
        progressBar_unpair.visibility = View.VISIBLE
        val loginRequest:MutableMap<String, Any?> = mutableMapOf(
            "name" to fbUser["name"],
            "profile_pic" to ((fbUser["picture"] as JSONObject)["data"] as JSONObject)["url"],
            "_id" to fbUser["id"],
            "user_type" to "android",
            "locale" to "en",
            "invite_code" to "",
            "login_type" to "facebook"
        )

        if(fbUser.optString("gender") != null && fbUser.optString("gender") != ""){
            loginRequest["gender"] = fbUser.optString("gender").toUpperCase()
        }
        if(fbUser.optString("email") != null && fbUser.optString("email") != ""){
            loginRequest["emailId"] = fbUser.optString("email")
        }

        disposable =
            ApiService.instance.login(loginRequest)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(
                    { result -> showResult(result) },
                    { error -> showError(error.message) }
                )
    }
    override fun onPause() {
        super.onPause()
        disposable?.dispose()
    }

    private fun showResult(json: JsonObject) {
        progressBar_unpair.visibility = View.GONE
        if (json["success"].asBoolean == true) {
            val user: User? = Gson().fromJson(json, User::class.java)
            AppState.create().saveUser(user!!)
            FirebaseInstanceId.getInstance().instanceId
                .addOnCompleteListener(OnCompleteListener { task ->
                    if (!task.isSuccessful) {
                        Log.w("LoginActivity", "getInstanceId failed", task.exception)
                        return@OnCompleteListener
                    }

                    // Get new Instance ID token
                    val token = task.result?.token
                    if (token != null) {
                        Utils.sendFCMTokenToServer(token)
                    }


                })

            ApiService.unpaired = false
            Utils.redirectAfterLogin(user, this)

            Log.d("info", user.toString())
        } else {
            LoginManager.getInstance().logOut();
            Toast.makeText(applicationContext, json["message"].toString(), Toast.LENGTH_SHORT)
                .show()
        }
    }

    private fun showError(error:String?){
        Log.e("error", error)
        Toast.makeText(applicationContext, error, Toast.LENGTH_SHORT)
            .show()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        callbackManager?.onActivityResult(requestCode, resultCode, data)
        super.onActivityResult(requestCode, resultCode, data)
    }


}
