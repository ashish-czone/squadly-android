package com.czone.squadly.view.activities.pause_account_screen

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.RadioButton
import android.widget.Toast
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProviders
import com.czone.squadly.models.User
import com.google.gson.Gson
import com.google.gson.JsonObject
import kotlinx.android.synthetic.main.activity_pause_account_screen.*
import com.czone.squadly.R
import com.czone.squadly.utils.AppPreferences
import com.czone.squadly.utils.showToastLong
import com.czone.squadly.view.activities.home.HomeActivity
import com.czone.squadly.view_model.BaseViewModel


class PauseAccountActivity : AppCompatActivity() {

    private var options: ArrayList<RadioButton> = ArrayList()
    private var timeSec: Long? = null
    private lateinit var baseViewModel: BaseViewModel
    private var user: User? = null


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pause_account_screen)
        baseViewModel = ViewModelProviders.of(this).get(BaseViewModel::class.java)
        handlingResponse()

        user = AppPreferences.getUser()
        options.add(radio_button1)
        options.add(radio_button2)
        options.add(radio_button3)
        options.add(radio_button4)

        if (user!!.userDetails.is_leader) {
            radio_button1.setOnClickListener {
                selectRadio(it, 2 * 24 * 60 * 60)
            }
            radio_button2.setOnClickListener {
                selectRadio(it, 7 * 24 * 60 * 60)
            }
            radio_button3.setOnClickListener {
                selectRadio(it, 30 * 24 * 60 * 60)
            }
            radio_button4.setOnClickListener {
                selectRadio(it, 50000 * 24 * 60 * 60)
            }

            pause_account_btn.setOnClickListener {
                //            AppPreferences.saveState("login_reason", searchingFor.toString())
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
            super.onBackPressed()
        }
    }

    private fun handlingResponse() {
        baseViewModel.getResponse().observe(this, Observer { response ->
            baseViewModel.hideProgressDialog()
            if (response.success)
                showResult(response.data!!)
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
        user = AppPreferences.getUser()
        val pauseAccountRequest: MutableMap<String, Any?> = mutableMapOf(
            "_id" to user?.userDetails?._id.toString(),
            "time_sec" to timeSec.toString()
        )
        baseViewModel.showProgressDialog(this)
        baseViewModel.pauseAccount(pauseAccountRequest)

        /*disposable =
            ApiService.instance.pauseAccount(pauseAccountRequest)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(
                    { result -> showResult(result) },
                    { error -> showError(error.message) }
                )*/

    }

    private fun showResult(json: JsonObject) {
        if (json["success"].asBoolean) {
            val user: User? = Gson().fromJson(json, User::class.java)
            AppPreferences.saveUser(user!!)
            Log.d("info", user.toString())
            val duration = Toast.LENGTH_SHORT
            Toast.makeText(applicationContext, json["message"].toString(), duration)
                .show()
//            paused_account.visibility = View.VISIBLE
            startActivity(Intent(this, HomeActivity::class.java))

        } else if (!json["success"].asBoolean) {
            Log.d("error", json["message"].toString())
            json["message"].toString().showToastLong(this)


        }
    }

    private fun showError(error: String?) {
        Log.e("error", error)
        error?.showToastLong(this)
    }

    override fun onDestroy() {
        super.onDestroy()
        baseViewModel.clearDisposables()
    }

}
