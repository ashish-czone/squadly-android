package com.czone.squadly.views.activities.account_handling_screens

import android.content.Intent
import android.os.Bundle
import com.czone.squadly.R
import com.czone.squadly.utils.AppConstants.MATCHES
import com.czone.squadly.utils.AppConstants.MESSAGES
import com.czone.squadly.utils.showToastLong
import com.czone.squadly.views.activities.BaseActivity
import kotlinx.android.synthetic.main.activity_settings_screen.*

class SettingsActivity : BaseActivity() {


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings_screen)

        tv_app_id.text = appPreferences.getUser()?.userDetails?._id

        pause_account.setOnClickListener {
            val tsLong = System.currentTimeMillis() / 1000
            val user = appPreferences.getUser()
            if (user?.userDetails?.pause != null) {
                val pauseTime = user.userDetails.pause?.get("time")!!
                if (pauseTime < tsLong)
                    startActivity(Intent(this, PauseAccountActivity::class.java))
                else
                    "Account is Already Paused".showToastLong(this)
            } else
                startActivity(Intent(this, PauseAccountActivity::class.java))
        }

        delete_account.setOnClickListener {
            startActivity(Intent(this, DeleteAccountActivity::class.java))
        }

        toolbar_settings.setNavigationOnClickListener {
            onBackPressed()
        }

        matches_switch.isChecked = appPreferences.getStateBoolean(MATCHES)
        messages_switch.isChecked = appPreferences.getStateBoolean(MESSAGES)

        matches_switch.setOnCheckedChangeListener { _, isChecked ->
            appPreferences.saveStateBoolean(MATCHES, isChecked)
        }

        messages_switch.setOnCheckedChangeListener { _, isChecked ->
            appPreferences.saveStateBoolean(MESSAGES, isChecked)
        }


    }
}
