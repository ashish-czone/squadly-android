package com.czone.squadly.view.activities.invite_code_valid

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import com.czone.squadly.utils.AppState
import com.czone.squadly.models.User
import com.czone.squadly.R
import com.czone.squadly.api.ApiService
import com.czone.squadly.view.activities.login_for_invite.LoginForInvite
import com.czone.squadly.view.activities.on_boarding_complete_screen.OnBoardingCompleteScreen
import com.google.gson.Gson
import com.google.gson.JsonObject
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.schedulers.Schedulers
import io.reactivex.disposables.Disposable


class InviteCodeValid : AppCompatActivity() {

    private lateinit var correct_code_btn: Button;
    private lateinit var incorrect_code_btn: Button;
    private lateinit var name: TextView;
    var disposable: Disposable? = null

    private lateinit var codeName:String
    private lateinit var inviteCodeName:String
    private var user: User? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_invite_code_valid)

        user = AppState.create().getUser();

        codeName = intent.getStringExtra("inviteCodeUser")
        inviteCodeName = intent.getStringExtra("inviteCode")
        correct_code_btn = findViewById(R.id.correct_code_btn);
        correct_code_btn.setOnClickListener {

            if (user != null) {
                linkUser()

            } else {
                val intent = Intent(this, LoginForInvite::class.java)
                intent.putExtra("inviteCodeUser", codeName)
                intent.putExtra("inviteCode", inviteCodeName)
//               intent.putExtra("inviteCode", intent.getStringExtra("inviteCode"))
                startActivity(intent);
            }

        }

        incorrect_code_btn = findViewById(R.id.incorrect_code_btn);
        incorrect_code_btn.setOnClickListener {
            finish()

        }
        name = findViewById(R.id.name)
        name.text = "You entered the Invite code of " + codeName ?: ""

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

    private fun showResult(json: JsonObject){
        if(json["success"].asBoolean == true){
            val user: User? = Gson().fromJson(json, User::class.java)
            AppState.create().saveUser(user!!)
            val intent = Intent(this, OnBoardingCompleteScreen::class.java)
            // set the new task and clear flags
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            intent.putExtra("inviteCodeUser", codeName)

            startActivity(intent);
            user!!.userDetails.match_user_id = (json["userDetails"].asJsonObject)["match_user_id"].asString
        }else if(json["success"].asBoolean == false){
            Log.d("error", json["message"].toString());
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

    override fun onPause() {
        super.onPause()
        disposable?.dispose()
    }


}
