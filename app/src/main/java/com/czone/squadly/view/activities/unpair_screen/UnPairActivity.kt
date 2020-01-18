package com.czone.squadly.view.activities.unpair_screen

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.lifecycle.Observer
import com.czone.squadly.response_models.user_response.UserResponseModel
import com.czone.squadly.R
import com.czone.squadly.response_models.NormalStatusResponse
import com.czone.squadly.utils.AppPreferences
import com.czone.squadly.utils.showToastLong
import com.czone.squadly.view.activities.unpaired_screen.UnPairedActivity
import com.czone.squadly.view.activities.BaseActivity
import com.google.gson.Gson
import com.google.gson.JsonObject
import kotlinx.android.synthetic.main.activity_unpair_screen.*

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
            onBackPressed()
        }
    }

    private fun handlingResponse() {
        baseViewModel?.apply {
            modelResponse.observe (this@UnPairActivity, Observer { response ->
            hideProgressDialog()
                if(response.success)
                    showResult(response.data!! as NormalStatusResponse)
                else showError(response.errorMessage)

        })
        }
    }


    private fun unLinkUser() {
        baseViewModel?.showProgressDialog(this)
        val user = AppPreferences.getUser()
        val unLinkUserRequest:MutableMap<String, Any?> = mutableMapOf(
            "_id" to user?.userDetails?._id.toString()
        )
        baseViewModel?.unlinkPair(unLinkUserRequest)
    }
    private fun showResult(response:NormalStatusResponse) {
        if (response.success) {
            //AppPreferences.saveUser(user!!)
            //Log.d("info", user.toString())
            response.message?.showToastLong(this)
            AppPreferences.clearSharedPreferences()
            val intent = Intent(this, UnPairedActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)

        } else if(!response.success) showError(response.message)

    }

    override fun onDestroy() {
        super.onDestroy()
        baseViewModel?.clearDisposables()
    }
}
