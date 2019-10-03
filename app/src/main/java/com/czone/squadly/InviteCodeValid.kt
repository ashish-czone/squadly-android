package com.czone.squadly

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Button

class InviteCodeValid : AppCompatActivity() {

    private lateinit var correct_code_btn: Button;
    private lateinit var incorrect_code_btn: Button;



    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_invite_code_valid)

        correct_code_btn = findViewById(R.id.correct_code_btn);
        correct_code_btn.setOnClickListener {
            startActivity(Intent(this, LoginForInvite::class.java));
        }

        incorrect_code_btn = findViewById(R.id.incorrect_code_btn);
        incorrect_code_btn.setOnClickListener {
            startActivity(Intent(this, EnterInviteCodeScreen::class.java));
        }
    }
}
