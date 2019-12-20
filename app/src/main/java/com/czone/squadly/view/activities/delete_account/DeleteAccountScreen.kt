package com.czone.squadly.view.activities.delete_account

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Button
import android.widget.RadioButton
import android.widget.Toast
import com.czone.squadly.Models.User
import com.czone.squadly.R
import com.czone.squadly.api.ApiService
import com.czone.squadly.view.activities.login_activity.LoginActivity
import com.czone.squadly.utils.AppState
import com.google.gson.Gson
import com.google.gson.JsonObject
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.Disposable
import io.reactivex.schedulers.Schedulers
import kotlinx.android.synthetic.main.activity_delete_account_screen.*

class  DeleteAccountScreen : AppCompatActivity() {

    private lateinit var button1: RadioButton;
    private lateinit var button2: RadioButton;
    private lateinit var button3: RadioButton;
    private lateinit var button4: RadioButton;
    private lateinit var button5: RadioButton;
    private lateinit var button6: RadioButton;
    private lateinit var submitForBtn: Button;
    var disposable: Disposable? = null
    var user: User? = null
    private var options: ArrayList<RadioButton> = ArrayList();

    var reason:String? = null;

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_delete_account_screen)
        user = AppState.create().getUser();

        button1 = findViewById(R.id.radioButtonDelete1);
        button2 = findViewById(R.id.radioButtonDelete2);
        button3 = findViewById(R.id.radioButtonDelete3);
        button4 = findViewById(R.id.radioButtonDelete4);
        button5 = findViewById(R.id.radioButtonDelete5);
        button6 = findViewById(R.id.radioButtonDelete6);
        options.add(button1)
        options.add(button2)
        options.add(button3)
        options.add(button4)
        options.add(button5)
        options.add(button6)



        submitForBtn = findViewById<Button>(R.id.delete_account_btn);
        if(user!!.userDetails.is_leader) {
            button1.setOnClickListener {
                selectRadio(it, "I dont know how to use Squadly")
            }
            button2.setOnClickListener {
                selectRadio(it, "I can’t match my preference")
            }
            button3.setOnClickListener {
                selectRadio(it, "This is temporary, I’ll be back")
            }
            button4.setOnClickListener {
                selectRadio(it, "I get a lot of abusive messages")
            }
            button5.setOnClickListener {
                selectRadio(it ,"I received too many notifications")
            }
            button6.setOnClickListener {

                    selectRadio(it, "Other")


            }
            submitForBtn.setOnClickListener {
                if(reason == "Other" && input_reason.text.toString() == ""){
                    Toast.makeText(this, "Please enter a reason", Toast.LENGTH_LONG)
                        .show()
                    return@setOnClickListener
                }
                if(reason == "Other"){
                    reason = input_reason.text.toString()
                }
                //            AppState.create().saveState("login_reason", searchingFor.toString());
                if(reason == null){
                    Toast.makeText(this, "Please select a reason", Toast.LENGTH_LONG)
                        .show()
                    return@setOnClickListener
                }
                deleteAccount()
            }
            delete_msg.visibility = View.GONE
        }
        else{
            submitForBtn.alpha = 0.5f
            delete_message.alpha = 0.5f
            delete_reason_area.alpha = 0.5f
            options.forEach {
                it.isEnabled = false
            }
            delete_msg.visibility = View.VISIBLE
            input_reason.isEnabled = false
        }

        deleteAccountBackButton.setOnClickListener {
            finish()
        }

    }
    override fun onBackPressed() {
        finish()
    }
    fun selectRadio(btn: View, reason:String){
        button1.isChecked = false
        button2.isChecked = false
        button3.isChecked = false
        button4.isChecked = false
        button5.isChecked = false
        button6.isChecked = false
        (btn as RadioButton).isChecked = true
        this.reason = reason
    }


    private fun deleteAccount() {
//        val nameTxt: EditText = findViewById(R.id.input_name)
        val user = AppState.create().getUser();
        val deleteAccountRequest:MutableMap<String, Any?> = mutableMapOf(
            "_id" to user?.userDetails?._id.toString(),
            "reason" to reason
        )

        disposable =
            ApiService.instance.deleteAccount(deleteAccountRequest)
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
            Toast.makeText(applicationContext, "Account deleted successfully", duration)
                .show()
            AppState.create().clearUser()
            AppState.create().clearPartner()
            AppState.create().clearState("matches")
            AppState.create().clearState("messages")
            AppState.create().clearState("clearChats")
            AppState.create().clearMessages()
            val intent = Intent(applicationContext, LoginActivity::class.java)
            // set the new task and clear flags
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent);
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
