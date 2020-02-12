package me.neargroup.squadly.views.activities.pair_un_pair_screens

import android.content.Intent
import android.os.Bundle
import androidx.lifecycle.Observer
import kotlinx.android.synthetic.main.activity_unpair_screen.*
import me.neargroup.squadly.response_models.user_response.UserResponseModel
import me.neargroup.squadly.R
import me.neargroup.squadly.response_models.NormalStatusResponse
import me.neargroup.squadly.utils.showToastLong
import me.neargroup.squadly.views.activities.BaseActivity
import me.neargroup.squadly.views.activities.login_steps_screens.LoginActivity

class UnPairActivity : BaseActivity() {


    var user: UserResponseModel? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_unpair_screen)
        handlingResponse()
        correct_code_btn.setOnClickListener {
            unLinkUser()
        }
        
        take_me_back_btn.setOnClickListener {
            fireStoreViewModel.firebaseAnalytics("Unlink_Dismiss")
            onBackPressed()
        }
    }

    private fun handlingResponse() {
        apiViewModel.apply {
            modelResponse.observe (this@UnPairActivity, Observer { response ->
            hideProgressDialog()
                if(response.success)
                    showResult(response.data!! as NormalStatusResponse)
                else showError(response.errorMessage)

        })
        }
    }


    private fun unLinkUser() {
        apiViewModel.showProgressDialog(this)
        val user = appPreferences.getUser()
        val unLinkUserRequest:MutableMap<String, Any?> = mutableMapOf(
            "_id" to user?.userDetails?._id.toString()
        )
        apiViewModel.unlinkPair(unLinkUserRequest)
    }
    private fun showResult(response:NormalStatusResponse) {
        if (response.success) {
            fireStoreViewModel.firebaseAnalytics("Unlink_Success")
            response.message?.showToastLong(this)
            appPreferences.clearSharedPreferences()
            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)

        } else if(!response.success) {
            showError(response.message)
            fireStoreViewModel.firebaseAnalytics("Unlink_Failure")
        }

    }

    override fun onDestroy() {
        super.onDestroy()
        apiViewModel.clearDisposables()
    }
}
