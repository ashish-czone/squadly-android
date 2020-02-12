package me.neargroup.squadly.views.activities.login_steps_screens


import android.content.Intent
import android.os.Bundle
import me.neargroup.squadly.R
import me.neargroup.squadly.views.activities.BaseActivity
import com.super_rabbit.wheel_picker.OnValueChangeListener
import com.super_rabbit.wheel_picker.WheelPicker
import kotlinx.android.synthetic.main.activity_select_age_screen.*


class SelectAgeActivity : BaseActivity() {

    var age: Int = 24

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_select_age_screen)
        val user = appPreferences.getUser()
        
        select_age_picker.scrollToValue("24")
        select_age_picker.setOnValueChangeListener(object : OnValueChangeListener {
            override fun onValueChange(picker: WheelPicker, oldVal: String, newVal: String) {
                age = newVal.toInt()
//                    Toast.makeText(applicationContext, out, Toast.LENGTH_SHORT).show()
            }
        })

        age_submit_btn.setOnClickListener {
            user!!.userDetails.age = age
            appPreferences.saveUser(user)
            startActivity(Intent(applicationContext, TurnOnLocationActivity::class.java))
        }
    }
}
