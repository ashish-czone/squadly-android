package com.czone.squadly.view.activities.select_age_screen


import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.czone.squadly.R
import com.czone.squadly.utils.AppPreferences
import com.czone.squadly.view.activities.turn_on_location2_screen.TurnOnLocation2Screen
import com.czone.squadly.view.activities.turn_on_location_screen.TurnOnLocationScreen
import kotlinx.android.synthetic.main.activity_select_age_screen.*
import com.super_rabbit.wheel_picker.OnValueChangeListener
import com.super_rabbit.wheel_picker.WheelPicker


class SelectAgeScreen : AppCompatActivity() {

    var age: Int = 24

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_select_age_screen)
        val user = AppPreferences.getUser()
        
        select_age_picker.scrollToValue("24")
        select_age_picker.setOnValueChangeListener(object : OnValueChangeListener {
            override fun onValueChange(picker: WheelPicker, oldVal: String, newVal: String) {
                age = newVal.toInt()
//                    Toast.makeText(applicationContext, out, Toast.LENGTH_SHORT).show()
            }
        })

        age_submit_btn.setOnClickListener {
            user!!.userDetails.age = age
            AppPreferences.saveUser(user)

            if (user.userDetails.squad_id == null) {
                startActivity(Intent(applicationContext, TurnOnLocationScreen::class.java))
            } else {
                startActivity(Intent(applicationContext, TurnOnLocation2Screen::class.java))
            }
        }
    }
}
