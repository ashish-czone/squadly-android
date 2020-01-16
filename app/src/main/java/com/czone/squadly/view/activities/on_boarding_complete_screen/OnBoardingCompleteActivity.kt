package com.czone.squadly.view.activities.on_boarding_complete_screen

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.lifecycle.Observer
import com.czone.squadly.response_models.user_response_model.UserResponseModel
import com.czone.squadly.R
import com.czone.squadly.utils.AppPreferences
import com.czone.squadly.utils.showToastLong
import com.czone.squadly.view.activities.BaseActivity
import com.czone.squadly.view.activities.home.HomeActivity
import kotlinx.android.synthetic.main.activity_onboarding_complete_screen.*

class OnBoardingCompleteActivity : BaseActivity() {

    private var submitFor: Boolean = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_onboarding_complete_screen)
        val user = AppPreferences.getUser()
        handlingResponse()
        if (user != null) submitFor = user.userDetails.onboarded

        got_it_btn.setOnClickListener {
            // change this to boolean variable ???????
            AppPreferences.saveState("Onboarded", submitFor.toString())
            val intent = Intent(this, HomeActivity::class.java)
            // set the new task and clear flags
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
        }
        val inviteCodeUser = intent.getStringExtra("inviteCodeUser")
        if (inviteCodeUser != null) {
            tv_name.text = ("BOOM! You and $inviteCodeUser are all set")
            got_it_btn.isEnabled = true
            got_it_btn.alpha = 1f
        } else {
            got_it_btn.isEnabled = false
            got_it_btn.alpha = 0.5f
            val request: MutableMap<String, Any?> = mutableMapOf(
                "_id" to user?.userDetails?.matchUserId
            )
            baseViewModel?.showProgressDialog(this)
            baseViewModel?.getProfileDetails(request)
        }

    }


    private fun handlingResponse() {
        baseViewModel?.modelResponse?.observe(this, Observer { response ->
            baseViewModel?.hideProgressDialog()
            if (response.success) showResult(response.data!! as UserResponseModel)
            else if (response.error) showError(response.errorMessage)
        })
    }

    private fun showResult(partnerResponse: UserResponseModel) {
        if (partnerResponse.success) {
            tv_name.text = ("BOOM! You and ${partnerResponse.userDetails.name} are all set")
            AppPreferences.savePartner(partnerResponse)
            got_it_btn.isEnabled = true
            got_it_btn.alpha = 1f

        } else if (!partnerResponse.success) {
            partnerResponse.message?.showToastLong(this)
            got_it_btn.isEnabled = false
            got_it_btn.alpha = 0.5f
        }
    }

    private fun showError(error: String?) {
        Log.e("error", error!!)
        error.showToastLong(this)
    }
}
