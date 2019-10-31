package com.czone.squadly


import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import androidx.appcompat.app.AppCompatActivity
import android.widget.ArrayAdapter
import android.widget.Button
import com.czone.squadly.utils.AppState
import kotlinx.android.synthetic.main.activity_age.*


class AgeActivity : AppCompatActivity() {
    private lateinit var submitBtn: Button;

    private lateinit var ageList: ArrayList<Int>

    var check = 0
    var currentPosition:Int = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_age)
        var user = AppState.create().getUser();
        ageList = ArrayList<Int>()
        for (i in 13..99)
            ageList.add(i)

        val dataAdapter = ArrayAdapter<Int>(
            this,
            android.R.layout.simple_spinner_item, ageList
        )
        dataAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        select_age.adapter = dataAdapter


        submitBtn = findViewById(R.id.age_submit_btn)

        submitBtn.setOnClickListener {
            user!!.userDetails.age = ageList[currentPosition]
            AppState.create().saveUser(user);
//                AppState.create().saveState("age", submitFor.toString());
            startActivity(Intent(applicationContext, TurnOnLocationScreen::class.java))
        }

        select_age.onItemSelectedListener = object : AdapterView.OnItemSelectedListener{
            override fun onNothingSelected(parent: AdapterView<*>?) {

            }

            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                currentPosition = position

            }

        }

    }



}