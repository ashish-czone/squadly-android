package com.czone.squadly

import android.content.Intent
import android.support.v7.app.AppCompatActivity
import android.os.Bundle
import android.widget.LinearLayout
import android.widget.TextView

class SettingsScreen : AppCompatActivity() {

    private lateinit var pause_account: LinearLayout;
    private lateinit var delete_account: LinearLayout;

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings_screen)


        pause_account = findViewById(R.id.pause_account);
        pause_account.setOnClickListener {
            startActivity(Intent(this, PauseAccountScreen::class.java));
        }

        delete_account = findViewById(R.id.delete_account);
        delete_account.setOnClickListener {
            startActivity(Intent(this, DeleteAccountScreen::class.java));
        }

        var backBtn:LinearLayout = findViewById(R.id.SettingsBackBtn)
        backBtn.setOnClickListener {
            finish()
        }

    }
}
