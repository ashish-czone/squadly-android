package me.neargroup.squadly.views.activities.login_steps_screens

import android.content.Intent
import android.os.Bundle
import androidx.lifecycle.Observer
import kotlinx.android.synthetic.main.activity_onboarding_complete_screen.*
import me.neargroup.squadly.response_models.user_response.UserResponseModel
import me.neargroup.squadly.R
import me.neargroup.squadly.utils.showToastLong
import me.neargroup.squadly.views.activities.BaseActivity
import me.neargroup.squadly.views.activities.starting_screens.HomeActivity

class OnBoardingCompleteActivity : BaseActivity() {

    private var submitFor: Boolean = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_onboarding_complete_screen)
        val user = appPreferences.getUser()
        handlingResponse()
        if (user != null) submitFor = user.userDetails.onboarded!!

        got_it_btn.setOnClickListener {
            // change this to boolean variable ???????
            /* dummyViewModel?.showProgressDialog(this)
             Handler().postDelayed({
                 dummyViewModel?.hideProgressDialog()*/
            appPreferences.saveState("Onboarded", submitFor.toString())
            val intent = Intent(this, HomeActivity::class.java)
            // set the new task and clear flags
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            // }, 500)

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
            apiViewModel.showProgressDialog(this)
            apiViewModel.getProfileDetails(request)
        }

    }


    private fun handlingResponse() {
        apiViewModel.modelResponse.observe(this, Observer { response ->
            apiViewModel.hideProgressDialog()
            if (response.success) showResult(response.data!! as UserResponseModel)
            else if (response.error) showError(response.errorMessage)
        })
    }

    private fun showResult(partnerResponse: UserResponseModel) {
        if (partnerResponse.success) {
            tv_name.text = ("BOOM! You and ${partnerResponse.userDetails.name} are all set")
            appPreferences.savePartner(partnerResponse)
            got_it_btn.isEnabled = true
            got_it_btn.alpha = 1f

        } else if (!partnerResponse.success) {
            partnerResponse.message?.showToastLong(this)
            got_it_btn.isEnabled = false
            got_it_btn.alpha = 0.5f
        }
    }

}
