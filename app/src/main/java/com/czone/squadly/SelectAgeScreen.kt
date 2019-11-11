package com.czone.squadly


import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import androidx.appcompat.app.AppCompatActivity
import android.widget.ArrayAdapter
import android.widget.Button
import com.czone.squadly.Models.User
import com.czone.squadly.utils.AppState
//import kotlinx.android.synthetic.main.activity_age.*
import kotlinx.android.synthetic.main.activity_select_age_screen.*

import com.shawnlin.numberpicker.NumberPicker;
import com.super_rabbit.wheel_picker;


class SelectAgeScreen : AppCompatActivity() {
    private lateinit var submitBtn: Button;
    private lateinit var ageList: ArrayList<Int>
    var currentPosition:Int = 0



        override fun onCreate(savedInstanceState: Bundle?) {
            super.onCreate(savedInstanceState)
            setContentView(R.layout.activity_select_age_screen)
            var user = AppState.create().getUser();

            val numberPicker: NumberPicker = findViewById(R.id.select_age_picker) as NumberPicker

            submitBtn = findViewById(R.id.age_submit_btn)

            submitBtn.setOnClickListener {

                user!!.userDetails.age = numberPicker.value
                AppState.create().saveUser(user);
//                AppState.create().saveState("age", submitFor.toString());

                if(user.userDetails.squad_id == null){
                    startActivity(Intent(applicationContext, TurnOnLocationScreen::class.java))
                }else{
                    startActivity(Intent(applicationContext, TurnOnLocation2Screen::class.java))
                }
            }

        }



    }



