package com.czone.squadly.view.activities.enter_invite_code

import android.content.Intent
import android.graphics.Color
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.text.TextWatcher
import android.widget.Button
import android.widget.EditText
import com.czone.squadly.utils.Utils
import android.text.Editable
import android.util.Log
import android.view.View
import android.widget.Toast
import com.czone.squadly.R
import com.czone.squadly.api.ApiService
import com.czone.squadly.view.activities.invite_code_valid.InviteCodeValid
import com.czone.squadly.utils.AppState
import com.google.gson.JsonObject
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.schedulers.Schedulers
import io.reactivex.disposables.Disposable
import kotlinx.android.synthetic.main.activity_edit_your_profile_screen.*
import kotlinx.android.synthetic.main.activity_enter_invite_code_screen.*
import kotlinx.android.synthetic.main.activity_enter_invite_code_screen.progressBar_cyclic


class EnterInviteCodeScreen : AppCompatActivity() {

    private lateinit var helpButton: Button;
    private lateinit var invite_submit_btn: Button;
    private lateinit var invite_back_btn: Button;
    var disposable: Disposable? = null

    private var pinTxts: ArrayList<EditText> = ArrayList()

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_enter_invite_code_screen)

        helpButton = findViewById<Button>(R.id.invite_help_btn);
        helpButton.setOnClickListener {
            Utils.showCustomDialog(this, "What is Invite Code?", "Every person gets a unique invite code which can be used to add their partner in the profile.\n\n " +
                    "If you don’t have a invite code, then Log in with facebook.");
        }

        invite_back_btn = findViewById(R.id.invite_back_btn);
        invite_back_btn.setOnClickListener {
            finish()
        }

        invite_submit_btn = findViewById(R.id.invite_submit_btn);
        invite_submit_btn.setOnClickListener {
            progressBar_cyclic.visibility = View.VISIBLE
            checkInviteCode();

        }

        invite_code_field.onChange {  }

    }

    fun getPinEntry(): String{
        return invite_code_field.text.toString()
    }

    fun EditText.onChange(cb: (String) -> Unit) {
        this.addTextChangedListener(object : TextWatcher {

            override fun onTextChanged(s: CharSequence, start: Int, before: Int, count: Int) {
                // TODO Auto-generated method stub

                invite_submit_btn.isEnabled = getPinEntry().length == 6


            }

            override fun beforeTextChanged(
                s: CharSequence, start: Int,
                count: Int, after: Int
            ) {
                // TODO Auto-generated method stub

            }

            override fun afterTextChanged(s: Editable) {
                // TODO Auto-generated method stub
                Log.d("pin", getPinEntry())
                invite_submit_btn.isEnabled = getPinEntry().length == 6
                if(getPinEntry().length != 6){
                    invite_submit_btn.setTextColor(Color.parseColor("#80A2A2E0"))

                }else{
                    invite_submit_btn.setTextColor(Color.parseColor("#5252C3"))
                }

            }

        })
    }

    private fun checkInviteCode() {
        val user = AppState.create().getUser();
        val checkInviteCodeRequest:MutableMap<String, Any?> = mutableMapOf(

            "_id" to user?.userDetails?._id,
            "invite_code" to getPinEntry()
        )

        disposable =
            ApiService.instance.checkInviteCode(checkInviteCodeRequest)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(
                    { result -> showResult(result) },
                    { error -> showError(error.message) }
                )
    }

    private fun showResult(result: JsonObject){
        progressBar_cyclic.visibility = View.GONE
        if(result["success"].asBoolean == true){
            val intent = Intent(this, InviteCodeValid::class.java)
            intent.putExtra("inviteCodeUser", result["name"].asString)
            intent.putExtra("inviteCode", getPinEntry())
            startActivity(intent);
        }else if(result["success"].asBoolean == false){
            progressBar_cyclic.visibility = View.GONE

            val duration = Toast.LENGTH_SHORT
            //Toast.makeText(applicationContext, result["message"].toString(), duration)
                //.show()
            Utils.showCustomDialog(this, "Invite Code doesn’t exist", "This invite code doesn’t exist.\n\nPlease verify the code or ask your partner to share it again.");

        }

        //ApiService.authUser = user

    }

    private fun showError(error:String?){
        Log.e("error", error)
    }

    override fun onPause() {
        super.onPause()
        disposable?.dispose()
    }
}


