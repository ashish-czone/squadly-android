package me.neargroup.squadly.views.activities.login_steps_screens

import android.content.Intent
import android.os.Bundle
import android.text.TextWatcher
import me.neargroup.squadly.utils.Utils
import android.text.Editable
import android.util.Log
import androidx.lifecycle.Observer
import kotlinx.android.synthetic.main.activity_enter_invite_code_screen.*
import me.neargroup.squadly.R
import me.neargroup.squadly.response_models.CheckInviteCodeResponse
import me.neargroup.squadly.utils.showToastLong
import me.neargroup.squadly.views.activities.BaseActivity


class EnterInviteCodeActivity : BaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_enter_invite_code_screen)
        handleSubmit()
        handlingResponse()
        invite_help_btn.setOnClickListener {
            Utils.showCustomDialog(this, "What is Invite Code?", "Every person gets a unique invite code which can be used to add their partner in the profile.\n\n " +
                    "If you don’t have a invite code, then Log in with facebook.")
        }

        invite_back_btn.setOnClickListener {
            finish()
        }

        invite_submit_btn.setOnClickListener {
            checkInviteCode()
        }

        invite_code_field.addTextChangedListener(object : TextWatcher {

            override fun onTextChanged(s: CharSequence, start: Int, before: Int, count: Int) {
                handleSubmit()
            }

            override fun beforeTextChanged(
                s: CharSequence, start: Int,
                count: Int, after: Int
            ) {
            }

            override fun afterTextChanged(s: Editable) {
                // TODO Auto-generated method stub
                Log.d("pin", getPinEntry())


            }

        })

    }

    private fun handleSubmit() {
        invite_submit_btn.isEnabled = getPinEntry().length == 6
        if(getPinEntry().length != 6) invite_submit_btn.alpha = 0.5f
        else invite_submit_btn.alpha = 1f
    }

    private fun handlingResponse() {
        apiViewModel.modelResponse.observe(this, Observer { response ->
            apiViewModel.hideProgressDialog()
            if (response.success) showResult(response.data!! as CheckInviteCodeResponse)
            else if (response.error) response.errorMessage?.showToastLong(this@EnterInviteCodeActivity)
        })
    }

    fun getPinEntry(): String{
        return invite_code_field.text.toString()
    }


    private fun checkInviteCode() {
        val user = appPreferences.getUser()
        val checkInviteCodeRequest:MutableMap<String, Any?> = mutableMapOf(
            "_id" to user?.userDetails?._id,
            "invite_code" to getPinEntry()
        )
        apiViewModel.showProgressDialog(this)
        apiViewModel.checkInviteCode(checkInviteCodeRequest)
    }

    private fun showResult(response: CheckInviteCodeResponse){
        if(response.success!!){
            val intent = Intent(this, InviteCodeValidActivity::class.java)
            intent.putExtra("inviteCodeUser", response.name)
            intent.putExtra("inviteCode", getPinEntry())
            startActivity(intent)
        }else if(!response.success!!){
            //Toast.makeText(applicationContext, result["message"].toString(), duration)
                //.show()
            Utils.showCustomDialog(this, "Invite Code doesn’t exist", "This invite code doesn’t exist.\n\nPlease verify the code or ask your partner to share it again.")
        }

    }

    override fun onDestroy() {
        super.onDestroy()
        apiViewModel.clearDisposables()
    }
}


