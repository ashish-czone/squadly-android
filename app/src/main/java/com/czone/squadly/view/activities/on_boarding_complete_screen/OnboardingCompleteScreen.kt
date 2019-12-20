package com.czone.squadly.view.activities.on_boarding_complete_screen

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import com.czone.squadly.Models.User
import com.czone.squadly.R
import com.czone.squadly.api.ApiService
import com.czone.squadly.view.activities.home.HomeActivity
import com.czone.squadly.utils.AppState
import com.google.gson.Gson
import com.google.gson.JsonObject
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.Disposable
import io.reactivex.schedulers.Schedulers

class OnboardingCompleteScreen : AppCompatActivity() {
    private lateinit var submitBtn: Button;

    var submitFor:Boolean = true;
    private lateinit var name: TextView;

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_onboarding_complete_screen)
        var user = AppState.create().getUser();
        if(user != null){
            submitFor = user.userDetails.Onboarded;
        }

        submitBtn = findViewById(R.id.got_it_btn)
        submitBtn.setOnClickListener {
            AppState.create().saveState("Onboarded", submitFor.toString());
            val intent = Intent(this, HomeActivity::class.java)
            // set the new task and clear flags
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent);
        }
        name = findViewById(R.id.name)
        val inviteCodeUser = intent.getStringExtra("inviteCodeUser")
        if(inviteCodeUser != null){
            name.text = "BOOM! You and " + inviteCodeUser + " are all set"?: ""
        }else{
            val request:MutableMap<String, Any?> = mutableMapOf(

                "_id" to user?.userDetails?.match_user_id
            )

            var disposable: Disposable =
                ApiService.instance.getProfile(request)
                    .subscribeOn(Schedulers.io())
                    .observeOn(AndroidSchedulers.mainThread())
                    .subscribe(
                        { result -> showResult(result) },
                        { error -> showError(error.message) }
                    )
        }

    }

    private fun showResult(result: JsonObject){
        if(result["success"].asBoolean == true){
            val partner = Gson().fromJson(result, User::class.java)
            name.text = "BOOM! You and " + partner.userDetails.name + " are all set"?: ""
            AppState.create().savePartner(partner!!)

        }else if(result["success"].asBoolean == false){

            val duration = Toast.LENGTH_SHORT
            Toast.makeText(applicationContext, result["message"].toString(), duration)
                .show()

        }

        //ApiService.authUser = user

    }

    private fun showError(error:String?){
        Log.e("error", error)
        Toast.makeText(applicationContext, error, Toast.LENGTH_SHORT)
            .show()
    }
}
