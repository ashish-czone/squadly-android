package com.czone.squadly

import android.content.Intent
import android.support.v7.app.AppCompatActivity
import android.os.Bundle
import android.widget.Button

class LoginForInvite : AppCompatActivity() {

    private lateinit var login_with_fb_btn: Button;

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login_for_invite)

        login_with_fb_btn = findViewById(R.id.login_with_fb_btn);
        login_with_fb_btn.setOnClickListener {
            startActivity(Intent(this, TurnOnLocation2Screen::class.java));
        }
    }
}
