package com.czone.squadly.views.activities.account_handling_screens

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import com.czone.squadly.R
import com.czone.squadly.utils.AppConstants.MATCHES
import com.czone.squadly.utils.AppConstants.MESSAGES
import com.czone.squadly.utils.AppPreferences
import kotlinx.android.synthetic.main.activity_settings_screen.*

class SettingsActivity : AppCompatActivity() {


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings_screen)


        pause_account.setOnClickListener {
            startActivity(Intent(this, PauseAccountActivity::class.java))
        }

        delete_account.setOnClickListener {
            startActivity(Intent(this, DeleteAccountActivity::class.java))
        }

        toolbar_settings.setNavigationOnClickListener {
            onBackPressed()
        }

        matches_switch.isChecked = AppPreferences.getStateBoolean(MATCHES)
        messages_switch.isChecked = AppPreferences.getStateBoolean(MESSAGES)

        matches_switch.setOnCheckedChangeListener { _, isChecked ->
            AppPreferences.saveStateBoolean(MATCHES,isChecked)
        }

        messages_switch.setOnCheckedChangeListener { compoundButton, isChecked ->
            AppPreferences.saveStateBoolean(MESSAGES,isChecked)
        }

        val user = AppPreferences.getUser()
        tv_app_id.text = user?.userDetails?._id
    }
}
