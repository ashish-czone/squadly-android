package com.czone.squadly

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import com.czone.squadly.utils.AppState
import androidx.core.content.ContextCompat.startActivity



class InviteCodeValid : AppCompatActivity() {

    private lateinit var correct_code_btn: Button;
    private lateinit var incorrect_code_btn: Button;
    private lateinit var name: TextView;




    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_invite_code_valid)

        var user = AppState.create().getUser();

        val codeName = intent.getStringExtra("inviteCodeUser")
        correct_code_btn = findViewById(R.id.correct_code_btn);
        correct_code_btn.setOnClickListener {

            if (user != null) {
                val intent = Intent(this, OnboardingCompleteScreen::class.java)

                intent.putExtra("inviteCodeUser", codeName)
                startActivity(intent);
            } else {
                val intent = Intent(this, LoginForInvite::class.java)
                intent.putExtra("inviteCodeUser", codeName)
                startActivity(intent);
            }

        }

        incorrect_code_btn = findViewById(R.id.incorrect_code_btn);
        incorrect_code_btn.setOnClickListener {
            finish()

        }
        name = findViewById(R.id.name)
        name.text = "You entered the Invite code of " + codeName ?: ""

    }
}
