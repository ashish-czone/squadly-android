package com.czone.squadly

import android.content.Intent
import android.support.v7.app.AppCompatActivity
import android.os.Bundle
import android.widget.Button

class SearchingForScreen : AppCompatActivity() {

    private lateinit var searchingForBtn: Button;

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_searching_for_screen)

        searchingForBtn = findViewById(R.id.searching_for_submit);
        searchingForBtn.setOnClickListener {
            startActivity(Intent(this, TurnOnLocationScreen::class.java));
        }
    }
}
