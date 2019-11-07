package com.czone.squadly

import android.content.Intent
import android.graphics.Color
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import com.czone.squadly.utils.AppState
import com.shawnlin.numberpicker.NumberPicker
import kotlinx.android.synthetic.main.activity_select_gender_screen.*
import kotlinx.android.synthetic.main.activity_select_gender_screen.view.*
import kotlinx.android.synthetic.main.activity_select_gender_screen.view.male_text

class SelectGenderScreen : AppCompatActivity() {
    private lateinit var submitBtn: Button;
    private var options: ArrayList<LinearLayout> = ArrayList();
    var gender:String? = null;


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_select_gender_screen)
        var user = AppState.create().getUser();

        val option1:LinearLayout = findViewById(R.id.male_block)
        option1.setOnClickListener {
            onOptionClicked(it,"MALE")
        }
        options.add(option1)

        val option2: LinearLayout = findViewById(R.id.female_block)
        option2.setOnClickListener {
            onOptionClicked(it,"FEMALE")
        }
        options.add(option2)

        submitBtn = findViewById(R.id.submit_btn)
        submitBtn.setOnClickListener {
            user!!.userDetails.gender = gender
            AppState.create().saveUser(user);
            if(user.userDetails.squad_id == null){
                startActivity(Intent(applicationContext, SearchingForScreen::class.java))
            }else{
                startActivity(Intent(applicationContext, SelectAgeScreen::class.java))
            }
//                AppState.create().saveState("age", submitFor.toString());

        }

        submitBtn.isEnabled = false
    }

    fun onOptionClicked(view: View, value: String){
        if(value == "MALE"){
            male_block.setBackgroundColor(Color.parseColor("#5252C3"))
            male_text.setTextColor(Color.parseColor("#FFFFFF"))
            female_block.setBackgroundColor(Color.parseColor("#F0F0FF"))
            female_text.setTextColor(Color.parseColor("#333333"))
            male_image.setImageResource(R.drawable.white_male)
            female_image.setImageResource(R.drawable.female_icon)

            gender = "MALE"
        }else{
            male_block.setBackgroundColor(Color.parseColor("#F0F0FF"))
            male_text.setTextColor(Color.parseColor("#333333"))
            female_block.setBackgroundColor(Color.parseColor("#5252C3"))
            female_text.setTextColor(Color.parseColor("#FFFFFF"))
            male_image.setImageResource(R.drawable.male_icon)
            female_image.setImageResource(R.drawable.white_female)
            gender = "FEMALE"
        }
        submitBtn.isEnabled = true


    }
}
