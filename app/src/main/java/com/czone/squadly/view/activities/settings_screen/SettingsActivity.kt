package com.czone.squadly.view.activities.settings_screen

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import com.czone.squadly.R
import com.czone.squadly.utils.AppConstants.matches
import com.czone.squadly.utils.AppConstants.messages
import com.czone.squadly.utils.AppPreferences
import com.czone.squadly.view.activities.delete_account.DeleteAccountActivity
import com.czone.squadly.view.activities.pause_account_screen.PauseAccountActivity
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

        matches_switch.isChecked = AppPreferences.getStateBoolean(matches)
        messages_switch.isChecked = AppPreferences.getStateBoolean(messages)

        matches_switch.setOnCheckedChangeListener { _, isChecked ->
            AppPreferences.saveStateBoolean(matches,isChecked)
        }

        messages_switch.setOnCheckedChangeListener { compoundButton, isChecked ->
            AppPreferences.saveStateBoolean(messages,isChecked)
        }

        val partner = AppPreferences.getPartner()
        if(partner != null) {
            val user = AppPreferences.getUser()
            tv_app_id.text = user?.userDetails?._id
        }

    }
}
