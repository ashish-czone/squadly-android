package com.czone.squadly.view.activities.select_gender_screen

import android.content.Intent
import android.graphics.Color
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import com.czone.squadly.R
import com.czone.squadly.utils.AppPreferences
import com.czone.squadly.view.activities.searching_for_screen.SearchingForActivity
import com.czone.squadly.view.activities.select_age_screen.SelectAgeActivity
import kotlinx.android.synthetic.main.activity_select_gender_screen.*

class SelectGenderActivity : AppCompatActivity() {


    var gender: String? = null


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_select_gender_screen)
        val user = AppPreferences.getUser()


        male_block.setOnClickListener {
            onOptionClicked("MALE")
        }

        female_block.setOnClickListener {
            onOptionClicked("FEMALE")
        }

        submit_btn.setOnClickListener {
            user!!.userDetails.gender = gender
            AppPreferences.saveUser(user)
            if (user.userDetails.squad_id == null) {
                startActivity(Intent(applicationContext, SearchingForActivity::class.java))
            } else {
                startActivity(Intent(applicationContext, SelectAgeActivity::class.java))
            }
//                AppState.create().saveState("age", submitFor.toString())

        }

        submit_btn.isEnabled = false
    }

    private fun onOptionClicked(value: String) {
        if (value == "MALE") {
            male_block.setBackgroundResource(R.drawable.accentbg_br25)
            male_text.setTextColor(Color.parseColor("#FFFFFF"))
            female_block.setBackgroundResource(R.drawable.lightbg_br25)
            female_text.setTextColor(Color.parseColor("#333333"))
            male_icon.setImageResource(R.drawable.ic_male_active)
            female_icon.setImageResource(R.drawable.ic_female)
            gender = value
        } else {
            male_block.setBackgroundResource(R.drawable.lightbg_br25)
            male_text.setTextColor(Color.parseColor("#333333"))
            female_block.setBackgroundResource(R.drawable.accentbg_br25)
            female_text.setTextColor(Color.parseColor("#FFFFFF"))
            male_icon.setImageResource(R.drawable.ic_male)
            female_icon.setImageResource(R.drawable.ic_female_active)
            gender = value
        }
        submit_btn.isEnabled = true

    }
}
