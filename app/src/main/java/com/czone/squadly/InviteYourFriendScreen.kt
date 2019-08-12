package com.czone.squadly

import android.content.Intent
import android.support.v7.app.AppCompatActivity
import android.os.Bundle
import android.widget.Button

class InviteYourFriendScreen : AppCompatActivity() {

    private lateinit var already_have_code_btn: Button;

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_invite_your_friend_screen)

        already_have_code_btn = findViewById(R.id.turn_on_location_btn);
        already_have_code_btn.setOnClickListener {
            startActivity(Intent(this, EnterInviteCodeScreen::class.java));
        }
    }
}
