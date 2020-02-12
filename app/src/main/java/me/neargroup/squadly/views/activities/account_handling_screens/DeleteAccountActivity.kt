package me.neargroup.squadly.views.activities.account_handling_screens

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.RadioButton
import android.widget.Toast
import androidx.lifecycle.Observer
import kotlinx.android.synthetic.main.activity_delete_account_screen.*
import me.neargroup.squadly.response_models.user_response.UserResponseModel
import me.neargroup.squadly.R
import me.neargroup.squadly.response_models.NormalStatusResponse
import me.neargroup.squadly.views.activities.login_steps_screens.LoginActivity
import me.neargroup.squadly.utils.getTrimmedText
import me.neargroup.squadly.utils.showToastLong
import me.neargroup.squadly.views.activities.BaseActivity

class DeleteAccountActivity : BaseActivity() {

    //var disposable: Disposable? = null
    private var user: UserResponseModel? = null
    private var options: ArrayList<RadioButton> = ArrayList()

    private var reason: String? = null
    private var reasonNo = "1"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_delete_account_screen)
        handlingResponse()
        user = appPreferences.getUser()
        options.add(rb_delete_1)
        options.add(rb_delete_2)
        options.add(rb_delete_3)
        options.add(rb_delete_4)
        options.add(rb_delete_5)
        options.add(rb_delete_6)

        if (user!!.userDetails.isLeader) {
            rb_delete_1.setOnClickListener {
                selectRadio(it, "I dont know how to use Squadly")
                reasonNo = "1"
            }
            rb_delete_2.setOnClickListener {
                selectRadio(it, "I can’t match my preference")
                reasonNo = "2"
            }
            rb_delete_3.setOnClickListener {
                selectRadio(it, "This is temporary, I’ll be back")
                reasonNo = "3"
            }
            rb_delete_4.setOnClickListener {
                selectRadio(it, "I get a lot of abusive messages")
                reasonNo = "4"
            }
            rb_delete_5.setOnClickListener {
                selectRadio(it, "I received too many notifications")
                reasonNo = "5"
            }
            rb_delete_6.setOnClickListener {
                selectRadio(it, "Other")
                reasonNo = "6"
            }
            delete_account_btn.setOnClickListener {
                if (reason == "Other" && input_reason.getTrimmedText() == "") {
                    Toast.makeText(this, "Please enter a reason", Toast.LENGTH_LONG)
                        .show()
                    return@setOnClickListener
                } else if (reason == "Other") {
                    reason = input_reason.getTrimmedText()
                }
                //            appPreferences.saveState("login_reason", searchingFor.toString())
                else if (reason == null) {
                    Toast.makeText(this, "Please select a reason", Toast.LENGTH_LONG)
                        .show()
                    return@setOnClickListener
                }
                deleteAccount()
            }
            delete_msg.visibility = View.GONE
        } else {
            delete_account_btn.alpha = 0.5f
            delete_message.alpha = 0.5f
            delete_reason_area.alpha = 0.5f
            options.forEach {
                it.isEnabled = false
            }
            delete_msg.visibility = View.VISIBLE
            input_reason.isEnabled = false
        }

        toolbar_delete_account.setNavigationOnClickListener {
            fireStoreViewModel.firebaseAnalytics("Delete_Account_Dismiss")
            super.onBackPressed()
        }

    }


    private fun selectRadio(btn: View, reason: String) {
        rb_delete_1.isChecked = false
        rb_delete_2.isChecked = false
        rb_delete_3.isChecked = false
        rb_delete_4.isChecked = false
        rb_delete_5.isChecked = false
        rb_delete_6.isChecked = false
        (btn as RadioButton).isChecked = true
        this.reason = reason
    }


    private fun handlingResponse() {
        apiViewModel.modelResponse.observe(this, Observer { response ->
            apiViewModel.hideProgressDialog()
            if (response.success)
                showResult(response.data!! as NormalStatusResponse)
            else
                response.errorMessage?.showToastLong(this@DeleteAccountActivity)
        })
    }

    private fun deleteAccount() {
//        val nameTxt: EditText = findViewById(R.id.input_name)
        val user = appPreferences.getUser()
        val deleteAccountRequest: MutableMap<String, Any?> = mutableMapOf(
            "_id" to user?.userDetails?._id.toString(),
            "reason" to reason
        )
        apiViewModel.showProgressDialog(this)
        apiViewModel.deleteAccount(deleteAccountRequest)
    }

    private fun showResult(response: NormalStatusResponse) {
        if (response.success) {
            fireStoreViewModel.firebaseAnalytics("Delete_Account_Success_$reasonNo")
            Log.d("info", user.toString())
            response.message?.showToastLong(this)
            appPreferences.clearSharedPreferences()
            val intent = Intent(applicationContext, LoginActivity::class.java)
            // set the new task and clear flags
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
        } else if (!response.success) {
            fireStoreViewModel.firebaseAnalytics("Delete_Account_Failure_$reasonNo")
            Log.d("error", response.message!!)
            response.message?.showToastLong(this)
        }
    }


    override fun onDestroy() {
        super.onDestroy()
        apiViewModel.clearDisposables()
    }
}
