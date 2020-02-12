package me.neargroup.squadly.views.activities.login_steps_screens

import android.content.Intent
import android.os.Bundle
import androidx.lifecycle.Observer
import me.neargroup.squadly.response_models.user_response.UserResponseModel
import me.neargroup.squadly.R
import me.neargroup.squadly.views.activities.BaseActivity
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
        user = appPreferences.getUser()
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
        apiViewModel.modelResponse.observe(this, Observer { response ->
            apiViewModel.hideProgressDialog()
            if (response.success) showResult(response.data!! as UserResponseModel)
            else if (response.error) showError(response.errorMessage)
        })
    }

    private fun linkUser() {

        val linkUserRequest:MutableMap<String, Any?> = mutableMapOf(
            "_id" to user?.userDetails?._id.toString(),
            "invite_code" to intent.getStringExtra("inviteCode")
        )
        apiViewModel.showProgressDialog(this)
        /*disposable =
            ApiService.instance.linkUser(linkUserRequest)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(
                    { result -> showResult(result) },
                    { error -> showError(error.message) }
                )*/
        apiViewModel.linkUser(linkUserRequest)
    }

    private fun showResult(responseModel: UserResponseModel){
        if(responseModel.success){
            appPreferences.saveUser(responseModel)
            val intent = Intent(this, OnBoardingCompleteActivity::class.java)
            // set the new task and clear flags
            //intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            intent.putExtra("inviteCodeUser", codeName)
            fireStoreViewModel.firebaseAnalytics("Invite_Code_Success")
            startActivity(intent)
            //user.userDetails.matchUserId = (json["userDetails"].asJsonObject)["match_user_id"].asString
        }else if(!responseModel.success){
            fireStoreViewModel.firebaseAnalytics("Invite_Code_Failure")
            showError(responseModel.message)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        apiViewModel.clearDisposables()
    }


}
