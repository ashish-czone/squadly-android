package com.czone.squadly

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Button

class TurnOnLocation2Screen : AppCompatActivity() {

    private lateinit var turn_on_location2_btn: Button;

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_turn_on_location2_screen)

        turn_on_location2_btn = findViewById(R.id.turn_on_location2_btn);
        turn_on_location2_btn.setOnClickListener {
            startActivity(Intent(this, OnboardingCompleteScreen::class.java));
        }
    }
}
