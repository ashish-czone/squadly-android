package com.czone.squadly

import android.support.v7.app.AppCompatActivity
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.LinearLayout

class ShowMeScreen : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_show_me_screen)

        val option1:LinearLayout = findViewById(R.id.show_me_option_1)
        option1.setOnClickListener {
            hideViews()

            val img:ImageView = findViewById(R.id.show_me_option_1_img)
            img.visibility = View.VISIBLE

        }
        val option2:LinearLayout = findViewById(R.id.show_me_option_2)
        option2.setOnClickListener {
            hideViews()

            val img:ImageView = findViewById(R.id.show_me_option_2_img)
            img.visibility = View.VISIBLE

        }
        val option3:LinearLayout = findViewById(R.id.show_me_option_3)
        option3.setOnClickListener {
            hideViews()

            val img:ImageView = findViewById(R.id.show_me_option_3_img)
            img.visibility = View.VISIBLE

        }
        val option4:LinearLayout = findViewById(R.id.show_me_option_4)
        option4.setOnClickListener {
            hideViews()

            val img:ImageView = findViewById(R.id.show_me_option_4_img)
            img.visibility = View.VISIBLE

        }
    }

    fun hideViews(){
        val img1:ImageView = findViewById(R.id.show_me_option_1_img)
        img1.visibility = View.INVISIBLE
        val img2:ImageView = findViewById(R.id.show_me_option_2_img)
        img2.visibility = View.INVISIBLE
        val img3:ImageView = findViewById(R.id.show_me_option_3_img)
        img3.visibility = View.INVISIBLE
        val img4:ImageView = findViewById(R.id.show_me_option_4_img)
        img4.visibility = View.INVISIBLE
    }
}
