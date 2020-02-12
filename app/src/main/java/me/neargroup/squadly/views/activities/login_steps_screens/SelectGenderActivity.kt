package me.neargroup.squadly.views.activities.login_steps_screens

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import kotlinx.android.synthetic.main.activity_select_gender_screen.*
import me.neargroup.squadly.R
import me.neargroup.squadly.views.activities.BaseActivity

class SelectGenderActivity : BaseActivity() {


    var gender: String? = null


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_select_gender_screen)
        val user = appPreferences.getUser()


        male_block.setOnClickListener {
            onOptionClicked("MALE")
        }

        female_block.setOnClickListener {
            onOptionClicked("FEMALE")
        }

        submit_btn.setOnClickListener {
            user!!.userDetails.gender = gender

            // analytics
            if(gender?.contains("MALE")!!) fireStoreViewModel.firebaseAnalytics("Selected_Male")
            else fireStoreViewModel.firebaseAnalytics("Selected_Female")

            appPreferences.saveUser(user)
            if (user.userDetails.squadId == null) {
                startActivity(Intent(applicationContext, SearchingForActivity::class.java))
            } else {
                startActivity(Intent(applicationContext, SelectAgeActivity::class.java))
            }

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
