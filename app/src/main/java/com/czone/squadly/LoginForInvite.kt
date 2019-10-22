package com.czone.squadly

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
import com.czone.squadly.api.ApiService
import com.czone.squadly.utils.AppState
import com.facebook.CallbackManager
import com.facebook.FacebookCallback
import com.facebook.FacebookException
import com.facebook.GraphRequest
import com.facebook.login.LoginManager
import com.facebook.login.LoginResult
import com.google.gson.Gson
import com.google.gson.JsonObject
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.Disposable
import io.reactivex.schedulers.Schedulers
import org.json.JSONObject

class LoginForInvite : AppCompatActivity() {

    private lateinit var loginBtn:Button;
    private lateinit var login_with_fb_btn: Button;
    private var callbackManager: CallbackManager? = null
    private val EMAIL = "email"

    var disposable: Disposable? = null
    private var user: User? = null
    private lateinit var codeNames:String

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

//        loginBtn = findViewById(R.id.login_with_facebook);
//        loginBtn.setOnClickListener {
//
//            //startActivity(Intent(this, SearchingForScreen::class.java));
//        }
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
                            linkUser()
                        } else {
                            Log.e("FBLOGIN_FAILD", `object`.toString())
                        }

                    } catch (e: Exception) {
                        e.printStackTrace()
                        //dismissDialogLogin()
                    }
                }

                val parameters = Bundle()
                parameters.putString("fields", "name,email,id,picture.type(large)")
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
        val loginRequest:MutableMap<String, Any?> = mutableMapOf(
            "name" to fbUser["name"],
            "profile_pic" to ((fbUser["picture"] as JSONObject)["data"] as JSONObject)["url"],
            "_id" to fbUser["id"],
            "user_type" to "android",
            "locale" to "en",
            "gender" to "MALE",
            "invite_code" to "",
            "login_type" to "facebook",
            "emailId" to "yugal.saini@cznetechnologies.com"
        )

        disposable =
            ApiService.instance.login(loginRequest)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(
                    { result -> showResult(result) },
                    { error -> showError(error.message) }
                )
    }
    private fun linkUser() {

        val linkUserRequest:MutableMap<String, Any?> = mutableMapOf(

            "_id" to user?.userDetails?._id.toString(),
            "invite_code" to intent.getStringExtra("inviteCode")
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
        if (json["success"].asBoolean == true) {
            //Decode result to user and save in state
            val user: User? = Gson().fromJson(json, User::class.java)
            AppState.create().saveUser(user!!)
            val codeName = intent.getStringExtra("inviteCodeUser")
            val intent = Intent(this, TurnOnLocation2Screen::class.java)

            intent.putExtra("inviteCodeUser", codeName)

            startActivity(intent);
            user!!.userDetails.match_user_id =
                (json["userDetails"].asJsonObject)["match_user_id"].asString
        } else if (json["success"].asBoolean == false) {
            Log.d("error", json["message"].toString());


        }
    }







    private fun showError(error:String?){
        Log.e("error", error)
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
