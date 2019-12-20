package com.czone.squadly.view.activities.login_for_invite

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.TextView
import com.czone.squadly.utils.Utils
import android.widget.Toast
import com.czone.squadly.Models.User
import com.czone.squadly.R
import com.czone.squadly.api.ApiService
import com.czone.squadly.view.activities.select_gender_screen.SelectGenderScreen
import com.czone.squadly.utils.AppState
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
import kotlinx.android.synthetic.main.activity_login_for_invite.*
import kotlinx.android.synthetic.main.activity_login_for_invite.progressBar_cyclic
import org.json.JSONObject
import java.util.*

class LoginForInvite : AppCompatActivity() {

    private lateinit var loginBtn:Button;
    //private lateinit var login_with_fb_btn: Button;
    private var callbackManager: CallbackManager? = null
    private val EMAIL = "email"

    var disposable: Disposable? = null
    private var user: User? = null
    private lateinit var codeNames:String
    private lateinit var inviteCodeNames:String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login_for_invite)


        val noSpamTxtView = findViewById<TextView>(R.id.no_spam_text_invite)
        Utils.makeLinks(
            noSpamTxtView,
            Pair("Why only FB Login?", View.OnClickListener {
                Utils.showCustomDialog(
                    this,
                    "Why only Facebook Login?",
                    "Using Facebook login, we ensure that all users in a squad are genuine. We also fetch photos," +
                            "and basic details to create your profile. We will never write on your wall!"
                );
            })
        )

        //loginBtn = findViewById(R.id.login_with_facebook);
        login_with_fb_btn.setOnClickListener {
            LoginManager.getInstance().logInWithReadPermissions(this, Arrays.asList("public_profile", "email"));
            //startActivity(Intent(this, SearchingForScreen::class.java));
        }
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
                         //   linkUser()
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
        val loginRequest:MutableMap<String, Any?> = mutableMapOf(
            "name" to fbUser["name"],
            "profile_pic" to ((fbUser["picture"] as JSONObject)["data"] as JSONObject)["url"],
            "_id" to fbUser["id"],
            "user_type" to "android",
            "locale" to "en",
            "invite_code" to "",
            "login_type" to "facebook"
        )

        if(fbUser.has("gender") && fbUser["gender"] != null){
            loginRequest["gender"] = fbUser["gender"].toString().toUpperCase()
        }else{
            loginRequest["gender"] = "MALE"
        }
        if(fbUser.has("email") && fbUser["email"] != null){
            loginRequest["emailId"] = fbUser["email"]
        }

        disposable =
            ApiService.instance.login(loginRequest)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(
                    { result -> loginResult(result) },
                    { error -> loginError(error.message) }
                )
    }

    private fun loginResult(json: JsonObject) {
        if (json["success"].asBoolean == true) {
            val user: User? = Gson().fromJson(json, User::class.java)
            AppState.create().saveUser(user!!)
            linkUser()
//            startActivity(Intent(this, SearchingForScreen::class.java));
            Log.d("info", user.toString())
        } else {

        }
    }
    private fun loginError(error:String?){
        Log.e("error", error)
    }
    private fun linkUser() {
        val inviteCodeNames = intent.getStringExtra("inviteCode")
        intent.putExtra("inviteCode", inviteCodeNames)
        val user = AppState.create().getUser();
//        val inviteCode = intent.getStringExtra("inviteCode")
        val linkUserRequest:MutableMap<String, Any?> = mutableMapOf(
            "_id" to user?.userDetails?._id.toString(),
            "invite_code" to inviteCodeNames
        )
        disposable =
            ApiService.instance.linkUser(linkUserRequest)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(
                    { result -> showResult(result) },
                    { error -> showError(error.message) }
                )


    }

//    private fun showResult(user: User){
//        AppState.create().saveUser(user)
//        val codeName = intent.getStringExtra("inviteCodeUser")
//        val intent = Intent(this, TurnOnLocation2Screen::class.java)
//        intent.putExtra("inviteCodeUser", codeName)
//        Log.d("info", user.toString())
//        startActivity(intent);
//
//    }

    private fun showResult(json: JsonObject) {
        progressBar_cyclic.visibility = View.GONE
        if (json["success"].asBoolean == true) {
            //Decode result to user and save in state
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



            val codeName = intent.getStringExtra("inviteCodeUser")
            val intent = Intent(this, SelectGenderScreen::class.java)

            intent.putExtra("inviteCodeUser", codeName)

            startActivity(intent);
            user!!.userDetails.match_user_id =
                (json["userDetails"].asJsonObject)["match_user_id"].asString
        } else if (json["success"].asBoolean == false) {
            Log.d("error", json["message"].toString());
            LoginManager.getInstance().logOut();
            val duration = Toast.LENGTH_SHORT
            Toast.makeText(applicationContext, json["message"].toString(), duration)
                .show()



        }
    }







    private fun showError(error:String?){
        Log.e("error", error)
        Toast.makeText(applicationContext, error, Toast.LENGTH_SHORT)
            .show()
    }
    override fun onPause() {
        super.onPause()
        disposable?.dispose()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        callbackManager?.onActivityResult(requestCode, resultCode, data)
        super.onActivityResult(requestCode, resultCode, data)
    }
}
