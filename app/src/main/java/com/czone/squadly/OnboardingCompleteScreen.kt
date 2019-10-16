package com.czone.squadly

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import com.czone.squadly.utils.AppState

class OnboardingCompleteScreen : AppCompatActivity() {
    private lateinit var submitBtn: Button;

    var submitFor:Boolean = true;
    private lateinit var name: TextView;

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_onboarding_complete_screen)
        var user = AppState.create().getUser();
        if(user != null){
            submitFor = user.userDetails.Onboarded;
        }

        submitBtn = findViewById(R.id.got_it_btn)
        submitBtn.setOnClickListener {
            AppState.create().saveState("Onboarded", submitFor.toString());
            startActivity(Intent(this, HomeActivity::class.java))
        }
        name = findViewById(R.id.name)
        name.text = "BOOM! You and " + intent.getStringExtra("inviteCodeUser") + " are all set"?: ""
    }
}
