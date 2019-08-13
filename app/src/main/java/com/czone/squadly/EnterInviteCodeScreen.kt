package com.czone.squadly

import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.support.v7.app.AppCompatActivity
import android.os.Bundle
import android.support.v7.app.AlertDialog
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Button
import com.czone.squadly.utils.CustomDialog


class EnterInviteCodeScreen : AppCompatActivity() {

    private lateinit var helpButton: Button;
    private lateinit var invite_submit_btn: Button;

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_enter_invite_code_screen)

        helpButton = findViewById<Button>(R.id.invite_help_btn);
        helpButton.setOnClickListener {
            CustomDialog.show(this, "Invite Code doesn't exist", "This invite code doesn’t exist. " +
                    "Please verify the code or ask your partner to share it again.");
        }

        invite_submit_btn = findViewById(R.id.invite_submit_btn);
        invite_submit_btn.setOnClickListener {
            startActivity(Intent(this, InviteCodeValid::class.java));
        }
    }


}
