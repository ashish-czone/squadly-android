package com.czone.squadly

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import androidx.appcompat.app.AlertDialog
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import com.czone.squadly.utils.Utils
import android.text.Editable
import android.util.Log
import android.widget.Toast
import com.czone.squadly.Models.User
import com.czone.squadly.api.ApiService
import com.czone.squadly.utils.AppState
import com.google.gson.JsonObject
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.schedulers.Schedulers
import org.json.JSONObject
import io.reactivex.disposables.Disposable
import kotlinx.android.synthetic.main.activity_enter_invite_code_screen.*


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
            checkInviteCode();

        }

//        val code1:EditText = findViewById(R.id.editInviteCode1)
//        code1.onChange {  }
//        pinTxts.add(code1)
//        val code2:EditText = findViewById(R.id.editInviteCode2)
//        code2.onChange {  }
//        pinTxts.add(code2)
//        val code3:EditText = findViewById(R.id.editInviteCode3)
//        code3.onChange {  }
//        pinTxts.add(code3)
//        val code4:EditText = findViewById(R.id.editInviteCode4)
//        code4.onChange {  }
//        pinTxts.add(code4)
//        val code5:EditText = findViewById(R.id.editInviteCode5)
//        code5.onChange {  }
//        pinTxts.add(code5)
//        val code6:EditText = findViewById(R.id.editInviteCode6)
//        code6.onChange {  }
//        pinTxts.add(code6)


    }

    fun getPinEntry(): String{
        var pin: String = "";
        pinTxts.forEach {
            pin += it.text;
        }
        return pin;
    }

    fun EditText.onChange(cb: (String) -> Unit) {
        this.addTextChangedListener(object : TextWatcher {

            override fun onTextChanged(s: CharSequence, start: Int, before: Int, count: Int) {
                // TODO Auto-generated method stub
                val text = currentFocus as TextView

                if (text != null && text.length() > 0) {
                    val next = text.focusSearch(View.FOCUS_RIGHT) // or FOCUS_FORWARD
                    if(next is EditText){
                        next.requestFocus()
                        invite_submit_btn.isEnabled = getPinEntry().length == 6
                    }


                }else{
                    val prev = text.focusSearch(View.FOCUS_LEFT) // or FOCUS_FORWARD
                    if(prev is EditText){
                        prev.requestFocus()
                        invite_submit_btn.isEnabled = getPinEntry().length == 6
                    }
                }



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
        if(result["success"].asBoolean == true){
            val intent = Intent(this, InviteCodeValid::class.java)
            intent.putExtra("inviteCodeUser", result["name"].asString)
            intent.putExtra("inviteCode", getPinEntry())
            startActivity(intent);
        }else if(result["success"].asBoolean == false){

            val duration = Toast.LENGTH_SHORT
            Toast.makeText(applicationContext, result["message"].toString(), duration)
                .show()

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


