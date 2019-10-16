package com.czone.squadly

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout

class PreferencesScreen : AppCompatActivity() {

    private lateinit var show_me: LinearLayout;

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_preferences_screen)

        show_me = findViewById(R.id.show_me);
        show_me.setOnClickListener {
            startActivity(Intent(this, ShowMeScreen::class.java));
        }

        var backBtn: LinearLayout = findViewById(R.id.PreferencesBackBtn)
        backBtn.setOnClickListener {
            finish()
        }
    }
}
