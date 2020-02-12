package me.neargroup.squadly.views.activities.account_handling_screens

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.RadioButton
import android.widget.Toast
import androidx.lifecycle.Observer
import kotlinx.android.synthetic.main.activity_pause_account_screen.*
import me.neargroup.squadly.response_models.user_response.UserResponseModel
import me.neargroup.squadly.R
import me.neargroup.squadly.utils.showToastLong
import me.neargroup.squadly.views.activities.BaseActivity


class PauseAccountActivity : BaseActivity() {

    private var options: ArrayList<RadioButton> = ArrayList()
    private var timeSec: Long? = null
    private var user: UserResponseModel? = null
    private var optionName = ""


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pause_account_screen)
        handlingResponse()

        user = appPreferences.getUser()
        options.add(radio_button1)
        options.add(radio_button2)
        options.add(radio_button3)
        options.add(radio_button4)

        if (user!!.userDetails.isLeader) {
            radio_button1.setOnClickListener {
                selectRadio(it, 2 * 24 * 60 * 60)
                optionName = "48"
            }
            radio_button2.setOnClickListener {
                selectRadio(it, 7 * 24 * 60 * 60)
                optionName = "Week"
            }
            radio_button3.setOnClickListener {
                selectRadio(it, 30 * 24 * 60 * 60)
                optionName = "Month"
            }
            radio_button4.setOnClickListener {
                selectRadio(it, 1200 * 24 * 60 * 60)
                optionName = "Indefinite"
            }

            pause_account_btn.setOnClickListener {
                //            appPreferences.saveState("login_reason", searchingFor.toString())
                if (timeSec == null) {
                    Toast.makeText(this, "Please select a reason", Toast.LENGTH_LONG)
                        .show()
                    return@setOnClickListener
                } else {
                    pauseAccount()
                }
            }
            pause_msg.visibility = View.GONE

        } else {
            pause_account_btn.alpha = 0.5f
            pause_account_options_wrapper.alpha = 0.5f
            pause_message_txt.alpha = 0.5f
            options.forEach {
                it.isEnabled = false
            }
            pause_msg.visibility = View.VISIBLE
        }


        toolbar_pause.setNavigationOnClickListener {
            fireStoreViewModel.firebaseAnalytics("Pause_Dismiss")
            super.onBackPressed()
        }
    }

    private fun handlingResponse() {
        apiViewModel.modelResponse.observe(this, Observer { response ->
            apiViewModel.hideProgressDialog()
            if (response.success)
                showResult(response.data!! as UserResponseModel)
            else
                showError(response.errorMessage)
        })
    }

    private fun selectRadio(btn: View, time: Long) {
        radio_button1.isChecked = false
        radio_button2.isChecked = false
        radio_button3.isChecked = false
        radio_button4.isChecked = false
        (btn as RadioButton).isChecked = true
        timeSec = time
    }

    private fun pauseAccount() {
//        val nameTxt: EditText = findViewById(R.id.input_name)
        user = appPreferences.getUser()
        val pauseAccountRequest: MutableMap<String, Any?> = mutableMapOf(
            "_id" to user?.userDetails?._id.toString(),
            "time_sec" to timeSec.toString()
        )
        apiViewModel.showProgressDialog(this)
        apiViewModel.pauseAccount(pauseAccountRequest)

        /*disposable =
            ApiService.instance.pauseAccount(pauseAccountRequest)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(
                    { result -> showResult(result) },
                    { error -> showError(error.message) }
                )*/

    }

    private fun showResult(userResponse: UserResponseModel) {

        if (userResponse.success) {
            fireStoreViewModel.firebaseAnalytics("Pause_Success_$optionName")
            appPreferences.saveUser(userResponse)
            Log.d("info", user.toString())
            userResponse.message?.showToastLong(this)
            finish()
            // check for this line is need or not
            //startActivity(Intent(this, HomeActivity::class.java))
        } else {
            fireStoreViewModel.firebaseAnalytics("Pause_Failure_$optionName")
            showError(userResponse.message)
        }
    }


    override fun onDestroy() {
        super.onDestroy()
        apiViewModel.clearDisposables()
    }

}
