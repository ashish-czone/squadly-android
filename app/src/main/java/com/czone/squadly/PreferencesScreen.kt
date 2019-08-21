package com.czone.squadly

import android.content.Intent
import android.support.v7.app.AppCompatActivity
import android.os.Bundle
import android.widget.Button

class PreferencesScreen : AppCompatActivity() {

    private lateinit var turn_on_location2_btn: Button;

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_preferences_screen)

        turn_on_location2_btn = findViewById(R.id.turn_on_location2_btn);
        turn_on_location2_btn.setOnClickListener {
            startActivity(Intent(this, ShowMeScreen::class.java));
        }
    }
}
