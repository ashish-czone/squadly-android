package com.czone.squadly

import android.content.Intent
import android.support.v7.app.AppCompatActivity
import android.os.Bundle
import android.widget.Button

class TurnOnLocationScreen : AppCompatActivity() {

    private lateinit var turnOnLocationBtn: Button;

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_turn_on_location_screen)

        turnOnLocationBtn = findViewById(R.id.turn_on_location_btn);
        turnOnLocationBtn.setOnClickListener {
            startActivity(Intent(this, InviteYourFriendScreen::class.java));
        }

    }
}
