package com.czone.squadly

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.Toast
import com.czone.squadly.Models.User
import com.czone.squadly.api.ApiService
import com.czone.squadly.ui.main.HomeFragment
import com.czone.squadly.utils.AppState
import com.google.gson.Gson
import com.google.gson.JsonObject
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.Disposable
import io.reactivex.schedulers.Schedulers
import kotlinx.android.synthetic.main.activity_edit_your_profile_screen.*
import kotlinx.android.synthetic.main.activity_pause_account_screen.*
import kotlinx.android.synthetic.main.activity_view_profile_of_partner_screen.*
import kotlinx.android.synthetic.main.fragment_home.*

class PauseAccountScreen : AppCompatActivity() {

    private lateinit var option1:RadioButton;
    private lateinit var option2:RadioButton;
    private lateinit var option3:RadioButton;
    private lateinit var option4:RadioButton;
    private lateinit var submitForBtn: Button;
    private var options: ArrayList<RadioButton> = ArrayList();
    var disposable: Disposable? = null
    var timeSec: Long = 0;

    var user: User? = null


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pause_account_screen)
        user = AppState.create().getUser();

        option1 = findViewById(R.id.radioButton1);
        option2 = findViewById(R.id.radioButton2);
        option3 = findViewById(R.id.radioButton3);
        option4 = findViewById(R.id.radioButton4)
        options.add(option1)
        options.add(option2)
        options.add(option3)
        options.add(option4)

//        options.forEachIndexed { index, linearLayout ->
//            if (index+1 == searchingFor){
//                showImage(searchingFor)
//            }
//            linearLayout.setOnClickListener {
//                onOptionClicked(it, index+1)
//            }
//        }




        submitForBtn = findViewById<Button>(R.id.pause_account_btn);
        if(user!!.userDetails.is_leader){
            option1.setOnClickListener {
                selectRadio(it, 2*24*60*60)
            }
            option2.setOnClickListener {
                selectRadio(it, 7*24*60*60)
            }
            option3.setOnClickListener {
                selectRadio(it, 30*24*60*60)
            }
            option4.setOnClickListener {
                selectRadio(it, 50000*24*60*60)
            }
            submitForBtn.setOnClickListener {
                //            AppState.create().saveState("login_reason", searchingFor.toString());

                pauseAccount()
            }
            pause_msg.visibility = View.GONE

        }else{
            submitForBtn.alpha = 0.5f
            pause_account_options_wrapper.alpha = 0.5f
            pause_message_txt.alpha = 0.5f
            options.forEach {
                it.isEnabled = false
            }
            Toast.makeText(applicationContext, "Only the inviting person can pause the account", Toast.LENGTH_SHORT)
                .show()
            pause_msg.visibility = View.VISIBLE
        }


        pauseAccountBackButton.setOnClickListener {
            finish()
        }
    }
    override fun onBackPressed() {
        finish()
    }

    fun selectRadio(btn: View, time: Long){
        option1.isChecked = false
        option2.isChecked = false
        option3.isChecked = false
        option4.isChecked = false
        (btn as RadioButton).isChecked = true
        timeSec = time
    }



    private fun pauseAccount() {
//        val nameTxt: EditText = findViewById(R.id.input_name)
        user = AppState.create().getUser();
        val pauseAccountRequest:MutableMap<String, Any?> = mutableMapOf(
            "_id" to user?.userDetails?._id.toString(),
            "time_sec" to timeSec.toString()
        )

        disposable =
            ApiService.instance.pauseAccount(pauseAccountRequest)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(
                    { result -> showResult(result) },
                    { error -> showError(error.message) }
                )
    }
    private fun showResult(json: JsonObject) {
        if (json["success"].asBoolean == true) {
            val user: User? = Gson().fromJson(json, User::class.java)
            AppState.create().saveUser(user!!)
            Log.d("info", user.toString())
            val duration = Toast.LENGTH_SHORT
            Toast.makeText(applicationContext, json["message"].toString(), duration)
                .show()
//            paused_account.visibility = View.VISIBLE
            startActivity(Intent(this, HomeFragment::class.java));

        } else if(json["success"].asBoolean == false){
            Log.d("error", json["message"].toString());
            val duration = Toast.LENGTH_SHORT
            Toast.makeText(applicationContext, json["message"].toString(), duration)
                .show()


        }
    }

    private fun showError(error:String?){
        Log.e("error", error)
    }

    override fun onPause() {
        super.onPause()
        disposable?.dispose()
    }

}
