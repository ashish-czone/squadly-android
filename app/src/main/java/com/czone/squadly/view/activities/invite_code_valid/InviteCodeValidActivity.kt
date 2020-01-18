package com.czone.squadly.view.activities.invite_code_valid

import android.content.Intent
import android.os.Bundle
import androidx.lifecycle.Observer
import com.czone.squadly.response_models.user_response.UserResponseModel
import com.czone.squadly.R
import com.czone.squadly.utils.AppPreferences
import com.czone.squadly.view.activities.BaseActivity
import com.czone.squadly.view.activities.on_boarding_complete_screen.OnBoardingCompleteActivity
import io.reactivex.disposables.Disposable
import kotlinx.android.synthetic.main.activity_invite_code_valid.*


class InviteCodeValidActivity : BaseActivity() {

    var disposable: Disposable? = null
    
    private lateinit var codeName:String
    private lateinit var inviteCodeName:String
    private var user: UserResponseModel? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_invite_code_valid)
        user = AppPreferences.getUser()
        handlingResponse()
        codeName = intent.getStringExtra("inviteCodeUser")!!
        inviteCodeName = intent.getStringExtra("inviteCode")!!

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
        baseViewModel?.modelResponse?.observe(this, Observer { response ->
            baseViewModel?.hideProgressDialog()
            if (response.success) showResult(response.data!! as UserResponseModel)
            else if (response.error) showError(response.errorMessage)
        })
    }

    private fun linkUser() {

        val linkUserRequest:MutableMap<String, Any?> = mutableMapOf(
            "_id" to user?.userDetails?._id.toString(),
            "invite_code" to intent.getStringExtra("inviteCode")
        )
        baseViewModel?.showProgressDialog(this)
        /*disposable =
            ApiService.instance.linkUser(linkUserRequest)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(
                    { result -> showResult(result) },
                    { error -> showError(error.message) }
                )*/
        baseViewModel?.linkUser(linkUserRequest)
    }

    private fun showResult(responseModel: UserResponseModel){
        if(responseModel.success){
            AppPreferences.saveUser(responseModel)
            val intent = Intent(this, OnBoardingCompleteActivity::class.java)
            // set the new task and clear flags
            //intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            intent.putExtra("inviteCodeUser", codeName)
            startActivity(intent)
            //user.userDetails.matchUserId = (json["userDetails"].asJsonObject)["match_user_id"].asString
        }else if(!responseModel.success){
            showError(responseModel.message)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        baseViewModel?.clearDisposables()
    }


}
