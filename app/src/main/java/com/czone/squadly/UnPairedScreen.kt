package com.czone.squadly

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.Toast
import com.czone.squadly.Models.User
import com.czone.squadly.api.ApiService
import com.czone.squadly.utils.AppState
import com.czone.squadly.utils.Utils
import com.google.gson.Gson
import com.google.gson.JsonObject
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.Disposable
import io.reactivex.schedulers.Schedulers
import kotlinx.android.synthetic.main.activity_unpaired.*

class UnPairedScreen : AppCompatActivity() {


    private lateinit var have_invite_btn: Button;
    private lateinit var fb_login_btn: Button;
    private lateinit var help_btn_unpaired: Button;
    var user: User? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_unpaired)


        fb_login_btn = findViewById(R.id.fb_login_btn)
        fb_login_btn.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))

        }

        have_invite_btn = findViewById(R.id.have_invite_btn)
        have_invite_btn.setOnClickListener {
            startActivity(Intent(this, EnterInviteCodeScreen::class.java))
        }

        help_btn_unpaired = findViewById(R.id.help_btn_unpaired)
        help_btn_unpaired.setOnClickListener {
            Utils.showCustomDialog(this, "What is Invite Code?", "Every person gets a unique invite code which can be used to add their partner in the profile. " +
                    "\n\nIf you don’t have a invite code, then Log in with facebook.");
        }
    }

}
