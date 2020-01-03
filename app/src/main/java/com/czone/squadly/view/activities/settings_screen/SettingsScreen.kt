package com.czone.squadly.view.activities.settings_screen

import android.content.Intent
import android.content.SharedPreferences
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.LinearLayout
import com.czone.squadly.R
import com.czone.squadly.view.activities.delete_account.DeleteAccountScreen
import com.czone.squadly.view.activities.pause_account_screen.PauseAccountScreen
import com.czone.squadly.utils.AppState
import kotlinx.android.synthetic.main.activity_settings_screen.*

class SettingsScreen : AppCompatActivity() {

    private lateinit var pause_account: LinearLayout
    private lateinit var delete_account: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings_screen)


        pause_account = findViewById(R.id.pause_account)
        pause_account.setOnClickListener {
            startActivity(Intent(this, PauseAccountScreen::class.java))
        }

        delete_account = findViewById(R.id.delete_account)
        delete_account.setOnClickListener {
            startActivity(Intent(this, DeleteAccountScreen::class.java))
        }

        val backBtn:LinearLayout = findViewById(R.id.SettingsBackBtn)
        backBtn.setOnClickListener {
            finish()
        }

        matches_switch.isChecked = AppState.prefs.getBoolean("matches", true)
        messages_switch.isChecked = AppState.prefs.getBoolean("messages", true)

        matches_switch.setOnCheckedChangeListener { compoundButton, isChecked ->
            val sharedPrefs: SharedPreferences = AppState.prefs
            val editor = sharedPrefs.edit()
            editor.putBoolean("matches", isChecked)
            editor.apply()
        }

        messages_switch.setOnCheckedChangeListener { compoundButton, isChecked ->
            val sharedPrefs: SharedPreferences = AppState.prefs
            val editor = sharedPrefs.edit()
            editor.putBoolean("messages", isChecked)
            editor.apply()
        }

        val partner = AppState.create().getPartner()
        if(partner != null) {
            val user = AppState.create().getUser()
            tv_app_id.text = user?.userDetails?._id
        }

    }
}
