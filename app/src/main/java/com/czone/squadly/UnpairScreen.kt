package com.czone.squadly

import android.content.Intent
import android.support.v7.app.AppCompatActivity
import android.os.Bundle
import android.widget.Button

class UnpairScreen : AppCompatActivity() {


    private lateinit var take_me_back_btn: Button;

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_unpair_screen)

        take_me_back_btn = findViewById(R.id.take_me_back_btn);
        take_me_back_btn.setOnClickListener {
            startActivity(Intent(this, EditYourProfileScreen::class.java));
        }
    }
}
