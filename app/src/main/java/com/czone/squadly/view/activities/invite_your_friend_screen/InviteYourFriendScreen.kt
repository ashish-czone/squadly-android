package com.czone.squadly.view.activities.invite_your_friend_screen

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Button
import com.czone.squadly.utils.AppState
import android.widget.*
import com.czone.squadly.R
import com.czone.squadly.view.activities.enter_invite_code.EnterInviteCodeScreen
import kotlinx.android.synthetic.main.activity_invite_your_friend_screen.*

class InviteYourFriendScreen : AppCompatActivity() {

    private lateinit var already_have_code_btn: Button;
    var inviteCode:String = "";
    private lateinit var invite_code: TextView;


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_invite_your_friend_screen)
        var user = AppState.create().getUser();
        if(user != null){
            inviteCode = user.userDetails.invite_code;
        }


        already_have_code_btn = findViewById<Button>(R.id.already_have_code_btn);
        already_have_code_btn.setOnClickListener {
            AppState.create().saveState("invite_code", inviteCode.toString());
            startActivity(Intent(this, EnterInviteCodeScreen::class.java));
        }

        // if the user selects copy
            // Gets a handle to the clipboard service.
        val copyBtn = findViewById<Button>(R.id.tap_to_copy)
        copyBtn.setOnClickListener {
            val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            val clip: ClipData = ClipData.newPlainText("simple text", inviteCode)
            clipboard.primaryClip = clip
            Toast.makeText(applicationContext, "Copied!", Toast.LENGTH_SHORT)
                .show()
        }

        invite_friend_btn.setOnClickListener {
            val sendIntent: Intent = Intent().apply {
                action = Intent.ACTION_SEND
                putExtra(Intent.EXTRA_TEXT, "Be my partner on Squadly and let's find interesting people to hang out with, download the app here: <link>\n" +
                        "Sign up using my invite code: $inviteCode and let's get started!")
                type = "text/plain"
            }

            val shareIntent = Intent.createChooser(sendIntent, null)
            startActivity(shareIntent)
        }

//        val invite_code = AppState.create().getState("invite_code")
//        a1lready_have_code_btn = findViewById(R.id.invite_friend_btn);
//        already_have_code_btn.setOnClickListener {
//            //AppState.create(applicationContext).saveState("login_reason", searchingFor.toString());
//            startActivity(Intent(this, EnterInviteCodeScreen::class.java));
//        }

        invite_code = findViewById(R.id.invite_code)
        invite_code.text = user?.userDetails?.invite_code ?: ""
    }
}
