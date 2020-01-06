package com.czone.squadly.view.activities.on_boarding_complete_screen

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
import com.czone.squadly.view.activities.home.HomeActivity
import com.czone.squadly.view_model.BaseViewModel
import com.google.gson.Gson
import com.google.gson.JsonObject
import kotlinx.android.synthetic.main.activity_onboarding_complete_screen.*

class OnBoardingCompleteActivity : AppCompatActivity() {

    private var submitFor:Boolean = true
    private lateinit var baseViewModel: BaseViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_onboarding_complete_screen)
        baseViewModel = ViewModelProviders.of(this).get(BaseViewModel::class.java)
        val user = AppPreferences.getUser()
        handlingResponse()
        if(user != null) submitFor = user.userDetails.Onboarded

        got_it_btn.setOnClickListener {
            // change this to boolean variable ???????
            AppPreferences.saveState("Onboarded", submitFor.toString())
            val intent = Intent(this, HomeActivity::class.java)
            // set the new task and clear flags
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
        }
        val inviteCodeUser = intent.getStringExtra("inviteCodeUser")
        if(inviteCodeUser != null){
            tv_name.text = ("BOOM! You and $inviteCodeUser are all set")
        }else{
            val request:MutableMap<String, Any?> = mutableMapOf(
                "_id" to user?.userDetails?.match_user_id
            )
            baseViewModel.showProgressDialog(this)
            baseViewModel.getProfileDetails(request)
        }

    }


    private fun handlingResponse() {
        baseViewModel.getResponse().observe(this, Observer { response ->
            baseViewModel.hideProgressDialog()
            if (response.success) showResult(response.data!!)
            else if (response.error) showError(response.errorMessage)
        })
    }

    private fun showResult(result: JsonObject){
        if(result["success"].asBoolean){
            val partner = Gson().fromJson(result, User::class.java)
            tv_name.text = ("BOOM! You and ${partner.userDetails.name} are all set")
            AppPreferences.savePartner(partner!!)

        }else if(!result["success"].asBoolean){
            val duration = Toast.LENGTH_SHORT
            Toast.makeText(applicationContext, result["message"].toString(), duration)
                .show()
            got_it_btn.isEnabled = false
        }
    }

    private fun showError(error:String?){
        Log.e("error", error)
        Toast.makeText(applicationContext, error, Toast.LENGTH_SHORT)
            .show()
    }
}
