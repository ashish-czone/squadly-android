package com.czone.squadly

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.Toast
import com.czone.squadly.Models.User
import com.czone.squadly.api.ApiService
import com.czone.squadly.utils.AppState
import com.google.gson.Gson
import com.google.gson.JsonObject
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.Disposable
import io.reactivex.schedulers.Schedulers

class UnPairedScreen : AppCompatActivity() {


    private lateinit var take_me_back_btn: Button;
    private lateinit var correct_code_btn: Button;
    var user: User? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_unpaired)
        correct_code_btn = findViewById(R.id.correct_code_btn);
        correct_code_btn.setOnClickListener {

        }

        take_me_back_btn = findViewById(R.id.take_me_back_btn);
        take_me_back_btn.setOnClickListener {
            finish()
        }
    }

}
