package com.czone.squadly

import android.content.Intent
import android.support.v7.app.AppCompatActivity
import android.os.Bundle
import android.text.Selection
import android.text.Spannable
import android.text.SpannableString
import android.text.Spanned
import android.text.method.LinkMovementMethod
import android.text.style.ClickableSpan
import android.view.View
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import com.czone.squadly.utils.Utils

class LoginActivity : AppCompatActivity() {

    private lateinit var my_text_view:TextView;
    private lateinit var help_btn: Button;
    private lateinit var loginBtn:Button;
    private lateinit var invite_code_btn:Button;


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)
        my_text_view = findViewById(R.id.my_text_view)
        Utils.makeLinks(
            my_text_view,
            Pair("Terms of Service", View.OnClickListener {
                Toast.makeText(applicationContext, "Terms of Service Clicked", Toast.LENGTH_SHORT).show()
            }),
            Pair("Privacy Policy", View.OnClickListener {
                Toast.makeText(applicationContext, "Privacy Policy Clicked", Toast.LENGTH_SHORT).show()
            }))

        val noSpamTxtView = findViewById<TextView>(R.id.no_spam)
        Utils.makeLinks(
            noSpamTxtView,
            Pair("Why only FB Login?", View.OnClickListener {
                Utils.showCustomDialog(this, "Why only Facebook Login?", "Using Facebook login, we ensure that all users in a squad are genuine. We also fetch photos," +
                        " and basic details to create your profile. \n\nWe will never write on your wall!");
            }))

        help_btn = findViewById<Button>(R.id.help_btn);
        help_btn.setOnClickListener {
            Utils.showCustomDialog(this, "What is Invite Code?", "Every person gets a unique invite code which can be used to add their partner in the profile. " +
                    "\n\nIf you don’t have a invite code, then Log in with facebook.");
        }

        loginBtn = findViewById(R.id.login_with_facebook);
        loginBtn.setOnClickListener {
            startActivity(Intent(this, SearchingForScreen::class.java));
        }
        invite_code_btn = findViewById(R.id.invite_code_btn);
        invite_code_btn.setOnClickListener {
            startActivity(Intent(this, EnterInviteCodeScreen::class.java));
        }
    }


}
