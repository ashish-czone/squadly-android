package com.czone.squadly

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import com.czone.squadly.utils.Utils

class LoginForInvite : AppCompatActivity() {

    private lateinit var login_with_fb_btn: Button;

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login_for_invite)

        val noSpamTxtView = findViewById<TextView>(R.id.no_spam_text_invite)
        Utils.makeLinks(
            noSpamTxtView,
            Pair("Why only FB Login?", View.OnClickListener {
                Utils.showCustomDialog(
                    this,
                    "Why only Facebook Login?",
                    "Using Facebook login, we ensure that all users in a squad are genuine. We also fetch photos," +
                            " and basic details to create your profile. We will never write on your wall!"
                );
            })
        )

        login_with_fb_btn = findViewById(R.id.login_with_fb_btn);
        login_with_fb_btn.setOnClickListener {
            startActivity(Intent(this, TurnOnLocation2Screen::class.java));
        }
    }
}
