package com.czone.squadly

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Button

class OnboardingCompleteScreen : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_onboarding_complete_screen)

        val submitBtn:Button = findViewById(R.id.got_it_btn)
        submitBtn.setOnClickListener {
            startActivity(Intent(this, HomeActivity::class.java))
        }
    }
}
