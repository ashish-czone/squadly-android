package com.czone.squadly

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Button
import com.czone.squadly.utils.AppState
import android.view.View
import android.widget.*

class InviteYourFriendScreen : AppCompatActivity() {

    private lateinit var already_have_code_btn: Button;

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_invite_your_friend_screen)

        val login_reason = AppState.create(applicationContext).getState("login_reason");
        already_have_code_btn = findViewById(R.id.invite_friend_btn);
        already_have_code_btn.setOnClickListener {
            //AppState.create(applicationContext).saveState("login_reason", searchingFor.toString());
            startActivity(Intent(this, EnterInviteCodeScreen::class.java));
        }
    }
}
