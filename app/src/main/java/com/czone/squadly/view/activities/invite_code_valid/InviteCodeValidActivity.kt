package com.czone.squadly.view.activities.invite_code_valid

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProviders
import com.czone.squadly.models.User
import com.czone.squadly.R
import com.czone.squadly.utils.AppPreferences
import com.czone.squadly.view.activities.login_for_invite.LoginForInviteActivity
import com.czone.squadly.view.activities.on_boarding_complete_screen.OnBoardingCompleteActivity
import com.czone.squadly.view_model.BaseViewModel
import com.google.gson.Gson
import com.google.gson.JsonObject
import io.reactivex.disposables.Disposable
import kotlinx.android.synthetic.main.activity_invite_code_valid.*


class InviteCodeValidActivity : AppCompatActivity() {

    var disposable: Disposable? = null

    private lateinit var baseViewModel: BaseViewModel
    private lateinit var codeName:String
    private lateinit var inviteCodeName:String
    private var user: User? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_invite_code_valid)
        baseViewModel = ViewModelProviders.of(this).get(BaseViewModel::class.java)
        user = AppPreferences.getUser()
        handlingResponse()
        codeName = intent.getStringExtra("inviteCodeUser")
        inviteCodeName = intent.getStringExtra("inviteCode")

        correct_code_btn.setOnClickListener {

            if (user != null) {
                linkUser()
            } /*else {
                val intent = Intent(this, LoginForInviteActivity::class.java)
                intent.putExtra("inviteCodeUser", codeName)
                intent.putExtra("inviteCode", inviteCodeName)
//               intent.putExtra("inviteCode", intent.getStringExtra("inviteCode"))
                startActivity(intent)
            }*/

        }

        incorrect_code_btn.setOnClickListener { finish() }

        name.text = ("You entered the Invite code of $codeName")

    }

    private fun handlingResponse() {
        baseViewModel.getResponse().observe(this, Observer { response ->
            baseViewModel.hideProgressDialog()
            if (response.success) showResult(response.data!!)
            else if (response.error) showError(response.errorMessage)
        })
    }

    private fun linkUser() {

        val linkUserRequest:MutableMap<String, Any?> = mutableMapOf(
            "_id" to user?.userDetails?._id.toString(),
            "invite_code" to intent.getStringExtra("inviteCode")
        )
        baseViewModel.showProgressDialog(this)
        /*disposable =
            ApiService.instance.linkUser(linkUserRequest)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(
                    { result -> showResult(result) },
                    { error -> showError(error.message) }
                )*/
        baseViewModel.linkUser(linkUserRequest)
    }

    private fun showResult(json: JsonObject){
        if(json["success"].asBoolean){
            val user: User? = Gson().fromJson(json, User::class.java)
            AppPreferences.saveUser(user!!)
            val intent = Intent(this, OnBoardingCompleteActivity::class.java)
            // set the new task and clear flags
            //intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            intent.putExtra("inviteCodeUser", codeName)
            startActivity(intent)
            user.userDetails.match_user_id = (json["userDetails"].asJsonObject)["match_user_id"].asString
        }else if(!json["success"].asBoolean){
            Log.d("error", json["message"].toString())
            val duration = Toast.LENGTH_SHORT
            Toast.makeText(applicationContext, json["message"].toString(), duration)
                .show()

        }
//
//        //ApiService.authUser = user
//
    }
    private fun showError(error:String?){
        Log.e("error", error)
    }

    override fun onDestroy() {
        super.onDestroy()
        baseViewModel.clearDisposables()
    }


}
