/*
package me.neargroup.squadly.view.activities.login_for_invite

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.TextView
import me.neargroup.squadly.utils.Utils
import android.widget.Toast
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProviders
import me.neargroup.squadly.response_models.user_response_model.UserResponseModel
import me.neargroup.squadly.R
import me.neargroup.squadly.utils.AppPreferences
import me.neargroup.squadly.view.activities.login_steps_screens.SelectGenderActivity
import me.neargroup.squadly.view_model.BaseViewModel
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
import io.reactivex.disposables.Disposable
import kotlinx.android.synthetic.main.activity_login_for_invite.*
import org.json.JSONObject
import java.util.*

// this screen is descarded for now
class LoginForInviteActivity : AppCompatActivity() {

    private var callbackManager: CallbackManager? = null
    var disposable: Disposable? = null
    private lateinit var baseViewModel: BaseViewModel
    private var requestLogin = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login_for_invite)
        baseViewModel = ViewModelProviders.of(this).get(BaseViewModel::class.java)
        handlingResponse()
        val noSpamTxtView = findViewById<TextView>(R.id.no_spam_text_invite)
        Utils.makeLinks(
            noSpamTxtView,
            Pair("Why only FB Login?", View.OnClickListener {
                Utils.showCustomDialog(
                    this,
                    "Why only Facebook Login?",
                    "Using Facebook login, we ensure that all users in a squad are genuine. We also fetch photos," +
                            "and basic details to create your profile. We will never write on your wall!"
                )
            })
        )

        //loginBtn = findViewById(R.id.login_with_facebook)
        login_with_fb_btn.setOnClickListener {
            LoginManager.getInstance()
                .logInWithReadPermissions(this, mutableListOf("public_profile", "email"))
            //startActivity(Intent(this, SearchingForScreen::class.java))
        }
        callbackManager = CallbackManager.Factory.create()
        //FB LOGIN
        LoginManager.getInstance().registerCallback(callbackManager, object :
            FacebookCallback<LoginResult> {
            override fun onSuccess(loginResult: LoginResult) {
                Log.d("FBLOGIN", loginResult.accessToken.token.toString())
                Log.d("FBLOGIN", loginResult.recentlyDeniedPermissions.toString())
                Log.d("FBLOGIN", loginResult.recentlyGrantedPermissions.toString())


                val request =
                    GraphRequest.newMeRequest(loginResult.accessToken) { responseObject, _ ->
                        try {
                            //here is the data that you want
                            Log.d("FBLOGIN_JSON_RES", responseObject.toString())

                            if (responseObject.has("id")) {
                                // handleSignInResultFacebook(responseObject)
                                login(responseObject)

                                //   linkUser()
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
        baseViewModel.getResponse().observe(this, Observer { response ->
            baseViewModel.hideProgressDialog()
            if (response.success) {
                if (requestLogin)
                    loginResult(response.data!!)
                else
                    showResult(response.data!!)
            } else if (response.error) {
                if (requestLogin)
                    loginError(response.errorMessage)
                else
                    showError(response.errorMessage)
            }
        })
    }

    private fun login(fbUser: JSONObject) {
        baseViewModel.showProgressDialog(this)
        val loginRequest: MutableMap<String, Any?> = mutableMapOf(
            "name" to fbUser["name"],
            "profile_pic" to ((fbUser["picture"] as JSONObject)["data"] as JSONObject)["url"],
            "_id" to fbUser["id"],
            "user_type" to "android",
            "locale" to "en",
            "invite_code" to "",
            "login_type" to "facebook"
        )

        if (fbUser.has("gender") && fbUser["gender"] != null) {
            loginRequest["gender"] = fbUser["gender"].toString().toUpperCase(Locale.UK)
        } else {
            loginRequest["gender"] = "MALE"
        }
        if (fbUser.has("email") && fbUser["email"] != null) {
            loginRequest["emailId"] = fbUser["email"]
        }

        */
/*disposable =
            ApiService.instance.login(loginRequest)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(
                    { result -> loginResult(result) },
                    { error -> loginError(error.message) }
                )*//*

        baseViewModel.login(loginRequest)
    }

    private fun loginResult(json: JsonObject) {
        if (json["success"].asBoolean) {
            val user: UserResponseModel? = Gson().fromJson(json, UserResponseModel::class.java)
            AppPreferences.saveUser(user!!)
            linkUser()
//            startActivity(Intent(this, SearchingForScreen::class.java))
            Log.d("info", user.toString())
        } else {
            Log.d("info", "error_in_login")
        }
    }

    private fun loginError(error: String?) {
        Log.e("error", error)
    }

    private fun linkUser() {
        val inviteCodeNames = intent.getStringExtra("inviteCode")
        intent.putExtra("inviteCode", inviteCodeNames)
        val user = AppPreferences.getUser()
//        val inviteCode = intent.getStringExtra("inviteCode")
        val linkUserRequest: MutableMap<String, Any?> = mutableMapOf(
            "_id" to user?.userDetails?._id.toString(),
            "invite_code" to inviteCodeNames
        )
        requestLogin = false
        baseViewModel.showProgressDialog(this)
        baseViewModel.linkUser(linkUserRequest)
        */
/*disposable =
            ApiService.instance.linkUser(linkUserRequest)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(
                    { result -> showResult(result) },
                    { error -> showError(error.message) }
                )*//*



    }

//    private fun showResult(user: User){
//        AppPreferences.saveUser(user)
//        val codeName = intent.getStringExtra("inviteCodeUser")
//        val intent = Intent(this, TurnOnLocation2Screen::class.java)
//        intent.putExtra("inviteCodeUser", codeName)
//        Log.d("info", user.toString())
//        startActivity(intent)
//
//    }

    private fun showResult(json: JsonObject) {
        if (json["success"].asBoolean) {
            //Decode result to user and save in state
            val user: UserResponseModel? = Gson().fromJson(json, UserResponseModel::class.java)
            AppPreferences.saveUser(user!!)

            FirebaseInstanceId.getInstance().instanceId
                .addOnCompleteListener(OnCompleteListener { task ->
                    if (!task.isSuccessful) {
                        Log.w("LoginActivity", "getInstanceId failed", task.exception)
                        return@OnCompleteListener
                    }

                    // Get new Instance ID token
                    val token = task.result?.token
                    if (token != null) {
                        //Utils.sendFCMTokenToServer(token)
                    }


                })


            val codeName = intent.getStringExtra("inviteCodeUser")
            val intent = Intent(this, SelectGenderActivity::class.java)

            intent.putExtra("inviteCodeUser", codeName)

            startActivity(intent)
            user.userDetails.matchUserId =
                (json["userDetails"].asJsonObject)["match_user_id"].asString
        } else if (!json["success"].asBoolean) {
            Log.d("error", json["message"].toString())
            LoginManager.getInstance().logOut()
            val duration = Toast.LENGTH_SHORT
            Toast.makeText(applicationContext, json["message"].toString(), duration)
                .show()


        }
    }


    private fun showError(error: String?) {
        Log.e("error", error)
        Toast.makeText(applicationContext, error, Toast.LENGTH_SHORT)
            .show()
    }

    override fun onDestroy() {
        super.onDestroy()
        baseViewModel.clearDisposables()
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        callbackManager?.onActivityResult(requestCode, resultCode, data)
        super.onActivityResult(requestCode, resultCode, data)
    }
}
*/
