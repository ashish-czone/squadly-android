package com.czone.squadly.view.activities.login_activity

import android.content.Intent
import android.content.pm.PackageManager
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Base64
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import com.czone.squadly.Models.User
import com.czone.squadly.R
import com.czone.squadly.api.ApiService
import com.czone.squadly.view.activities.enter_invite_code.EnterInviteCodeScreen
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
import kotlinx.android.synthetic.main.activity_login.*
import org.json.JSONObject
import java.security.MessageDigest
import java.util.*

class LoginActivity : AppCompatActivity() {

    private lateinit var my_text_view: TextView;
    private lateinit var help_btn: Button;
    private lateinit var loginBtn: Button;
    private lateinit var invite_code_btn: Button;

    private var callbackManager: CallbackManager? = null
    private val EMAIL = "email"


    var disposable: Disposable? = null


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)
        my_text_view = findViewById<TextView>(R.id.my_text_view)
        Utils.makeLinks(
            my_text_view,
            Pair("Terms of Service", View.OnClickListener {
                Toast.makeText(applicationContext, "Terms of Service Clicked", Toast.LENGTH_SHORT)
                    .show()
            }),
            Pair("Privacy Policy", View.OnClickListener {
                Toast.makeText(applicationContext, "Privacy Policy Clicked", Toast.LENGTH_SHORT)
                    .show()
            })
        )

        val noSpamTxtView = findViewById<TextView>(R.id.no_spam)
        Utils.makeLinks(
            noSpamTxtView,
            Pair("Why only FB Login?", View.OnClickListener {
                Utils.showCustomDialog(
                    this,
                    "Why only Facebook Login?",
                    "Using Facebook login, we ensure that all users in a squad are genuine. We also fetch photos," +
                            " and basic details to create your profile. \n\nWe will never write on your wall!"
                );
            })
        )

        help_btn = findViewById<Button>(R.id.help_btn);
        help_btn.setOnClickListener {
            Utils.showCustomDialog(
                this,
                "What is Invite Code?",
                "Every person gets a unique invite code which can be used to add their partner in the profile. " +
                        "\n\nIf you don’t have a invite code, then Log in with facebook."
            );
        }

        loginBtn = findViewById(R.id.login_with_facebook);
        loginBtn.setOnClickListener {


            LoginManager.getInstance()
                .logInWithReadPermissions(this, Arrays.asList("public_profile", "email"));
            //startActivity(Intent(this, SearchingForScreen::class.java));
        }
        invite_code_btn = findViewById(R.id.invite_code_btn);
        invite_code_btn.setOnClickListener {
            startActivity(Intent(this, EnterInviteCodeScreen::class.java));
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


                val request =
                    GraphRequest.newMeRequest(loginResult.accessToken) { `object`, response ->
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
        progressBar_cyclic.visibility = View.VISIBLE
        val loginRequest: MutableMap<String, Any?> = mutableMapOf(
            "name" to fbUser["name"],
            "profile_pic" to ((fbUser["picture"] as JSONObject)["data"] as JSONObject)["url"],
            "_id" to fbUser["id"],
            "user_type" to "android",
            "locale" to "en",
            "invite_code" to "",
            "login_type" to "facebook"
        )

        if (fbUser.optString("gender") != null && fbUser.optString("gender") != "") {
            loginRequest["gender"] = fbUser.optString("gender").toUpperCase()
        }
        if (fbUser.optString("email") != null && fbUser.optString("email") != "") {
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
        progressBar_cyclic.visibility = View.GONE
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


            Utils.redirectAfterLogin(user, this)

            Log.d("info", user.toString())
        } else {
            LoginManager.getInstance().logOut();
            Toast.makeText(applicationContext, json["message"].toString(), Toast.LENGTH_SHORT)
                .show()
        }
    }

    private fun showError(error: String?) {
        progressBar_cyclic.visibility = View.GONE
        Log.e("error", error)
        Toast.makeText(applicationContext, error, Toast.LENGTH_SHORT)
            .show()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        callbackManager?.onActivityResult(requestCode, resultCode, data)
        super.onActivityResult(requestCode, resultCode, data)
    }


}
