package com.czone.squadly.view.activities.select_age_screen


import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import android.widget.Button
import com.czone.squadly.R
import com.czone.squadly.view.activities.turn_on_location2_screen.TurnOnLocation2Screen
import com.czone.squadly.view.activities.turn_on_location_screen.TurnOnLocationScreen
import com.czone.squadly.utils.AppState
//import kotlinx.android.synthetic.main.activity_age.*
import com.super_rabbit.wheel_picker.OnValueChangeListener
import com.super_rabbit.wheel_picker.WheelPicker


class SelectAgeScreen : AppCompatActivity() {
    private lateinit var submitBtn: Button;
    private lateinit var ageList: ArrayList<Int>
    var age:Int = 24



        override fun onCreate(savedInstanceState: Bundle?) {
            super.onCreate(savedInstanceState)
            setContentView(R.layout.activity_select_age_screen)
            var user = AppState.create().getUser();

            val numberPicker: WheelPicker = findViewById(R.id.select_age_picker) as WheelPicker
            numberPicker.scrollToValue("24")
            numberPicker.setOnValueChangeListener(object : OnValueChangeListener {
                override fun onValueChange(picker: WheelPicker, oldVal: String, newVal: String) {
                    val out = String.format("Current: %s", newVal)
                    age = newVal.toInt()
//                    Toast.makeText(applicationContext, out, Toast.LENGTH_SHORT).show()
                }
            })

            submitBtn = findViewById(R.id.age_submit_btn)
            submitBtn.setOnClickListener {
                user!!.userDetails.age = age
                AppState.create().saveUser(user)

                if(user.userDetails.squad_id == null){
                    startActivity(Intent(applicationContext, TurnOnLocationScreen::class.java))
                }else{
                    startActivity(Intent(applicationContext, TurnOnLocation2Screen::class.java))
                }
            }
        }
    }
