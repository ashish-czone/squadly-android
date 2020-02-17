package me.neargroup.squadly.views.activities.login_steps_screens

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.lifecycle.Observer
import me.neargroup.squadly.response_models.user_response.UserResponseModel
import me.neargroup.squadly.R
import me.neargroup.squadly.response_models.FacebookLoginResponse
import me.neargroup.squadly.utils.Utils
import me.neargroup.squadly.views.activities.BaseActivity
import com.facebook.CallbackManager
import com.facebook.FacebookCallback
import com.facebook.FacebookException
import com.facebook.GraphRequest
import com.facebook.login.LoginManager
import com.facebook.login.LoginResult
import com.google.android.gms.tasks.OnCompleteListener
import com.google.firebase.iid.FirebaseInstanceId
import com.google.gson.Gson
import kotlinx.android.synthetic.main.activity_login.*
import me.neargroup.squadly.views.activities.MyWebViewActivity
import java.lang.Exception
import java.util.*


class LoginActivity : BaseActivity() {

    private var callbackManager: CallbackManager? = null


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)
        handlingResponse()
        Utils.makeLinks(
            my_text_view,
            Pair("Terms of Service", View.OnClickListener {
                val intent = Intent(this, MyWebViewActivity::class.java)
                intent.putExtra("url", "http://squadly.me/t_c.html")
                startActivity(intent)
            }),
            Pair("Privacy Policy", View.OnClickListener {
                val intent = Intent(this, MyWebViewActivity::class.java)
                intent.putExtra("url", "https://squadly.me/privacy_policy.html")
                startActivity(intent)
            })
        )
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

        /*help_btn.setOnClickListener {
            Utils.showCustomDialog(
                this,
                "What is Invite Code?",
                "Every person gets a unique invite code which can be used to add their partner in the profile. " +
                        "\n\nIf you don’t have a invite code, then Log in with facebook."
            )
        }*/

        login_with_facebook.setOnClickListener {
            LoginManager.getInstance()
                .logInWithReadPermissions(this, mutableListOf("public_profile", "email"))
            //startActivity(Intent(this, SearchingForScreen::class.java))
        }

        /*invite_code_btn.setOnClickListener {
            startActivity(Intent(this, EnterInviteCodeActivity::class.java))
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

                val request =
                    GraphRequest.newMeRequest(loginResult.accessToken) { resObject, _ ->
                        try {
                            //here is the data that you want
                            Log.d("FBLOGIN_JSON_RES", resObject.toString())
                            val fbLoginResponseModel = Gson().fromJson(
                                resObject.toString(),
                                FacebookLoginResponse::class.java
                            )
                            if (fbLoginResponseModel.id != null)
                            // handleSignInResultFacebook(resObject)
                                login(fbLoginResponseModel)
                            else
                                Log.e("FBLOGIN_FAILD", resObject.toString())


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
        apiViewModel.modelResponse.observe(this, Observer { response ->
            apiViewModel.hideProgressDialog()
            if (response.success)
                showResult(response.data!! as UserResponseModel)
            else if (response.error) showError(response.errorMessage)
        })
    }

    private fun login(fbUser: FacebookLoginResponse) {


        val loginRequest: MutableMap<String, Any?> = mutableMapOf(
            "name" to fbUser.name,
            "profile_pic" to fbUser.picture.data.url,
            "_id" to fbUser.id,
            "user_type" to "android",
            "locale" to "en",
            "invite_code" to "",
            "login_type" to "facebook"
        )

        if (fbUser.gender != null && fbUser.gender != "") {
            loginRequest["gender"] = fbUser.gender.toUpperCase(Locale.UK)
        }
        if (fbUser.email != null && fbUser.email != "") {
            loginRequest["emailId"] = fbUser.email
        }

        apiViewModel.showProgressDialog(this)
        apiViewModel.login(loginRequest)
    }

    override fun onDestroy() {
        super.onDestroy()
        apiViewModel.clearDisposables()
    }

    private fun showResult(userResponse: UserResponseModel) {
        if (userResponse.success) {
            appPreferences.saveUser(userResponse)
            //fireStoreViewModel.registerWithFireStore(user.userDetails._id)
            FirebaseInstanceId.getInstance().instanceId
                .addOnCompleteListener(OnCompleteListener { task ->
                    if (!task.isSuccessful) {
                        Log.w("LoginActivity", "getInstanceId failed", task.exception)
                        return@OnCompleteListener
                    }

                    // Get new Instance ID token
                    val token = task.result?.token
                    if (token != null) {
                        apiViewModel.sendFCMTokenToServer(token)
                    }
                })


            Utils.redirectAfterLogin(userResponse, this)
            fireStoreViewModel.firebaseAnalytics("Login_Facebook_Success")
            Log.d("info", userResponse.toString())
        } else {
            LoginManager.getInstance().logOut()
            fireStoreViewModel.firebaseAnalytics("Login_Facebook_Failure")
            Toast.makeText(applicationContext, userResponse.message, Toast.LENGTH_SHORT)
                .show()
        }
    }


    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        callbackManager?.onActivityResult(requestCode, resultCode, data)
        super.onActivityResult(requestCode, resultCode, data)
    }


}
