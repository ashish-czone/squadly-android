package com.czone.squadly.view.activities.unpair_screen

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.Toast
import com.czone.squadly.models.User
import com.czone.squadly.R
import com.czone.squadly.api.ApiService
import com.czone.squadly.view.activities.unpaired_screen.UnPairedActivity
import com.czone.squadly.utils.AppState
import com.google.gson.Gson
import com.google.gson.JsonObject
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.Disposable
import io.reactivex.schedulers.Schedulers

class UnpairScreen : AppCompatActivity() {


    private lateinit var take_me_back_btn: Button;
    private lateinit var correct_code_btn: Button;
    var disposable: Disposable? = null
    var user: User? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_unpair_screen)
        correct_code_btn = findViewById(R.id.correct_code_btn);
        correct_code_btn.setOnClickListener {
            unLinkUser()
        }

        take_me_back_btn = findViewById(R.id.take_me_back_btn);
        take_me_back_btn.setOnClickListener {
            finish()
        }
    }


    private fun unLinkUser() {
//        val nameTxt: EditText = findViewById(R.id.input_name)
        val user = AppState.create().getUser();
        val unLinkUserRequest:MutableMap<String, Any?> = mutableMapOf(
            "_id" to user?.userDetails?._id.toString()

        )

        disposable =
            ApiService.instance.unLinkUser(unLinkUserRequest)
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
            Toast.makeText(applicationContext, json["message"].toString(), Toast.LENGTH_SHORT)
                .show()
            AppState.create().clearUser()
            AppState.create().clearPartner()
            startActivity(Intent(this, UnPairedActivity::class.java))
        } else if(json["success"].asBoolean == false){
            Log.d("error", json["message"].toString());
            Toast.makeText(applicationContext, json["message"].toString(), Toast.LENGTH_SHORT)
                .show()


        }
    }

    private fun showError(error:String?){
        Log.e("error", error)
        Toast.makeText(applicationContext, error, Toast.LENGTH_SHORT)
            .show()
    }

    override fun onPause() {
        super.onPause()
        disposable?.dispose()
    }
}
