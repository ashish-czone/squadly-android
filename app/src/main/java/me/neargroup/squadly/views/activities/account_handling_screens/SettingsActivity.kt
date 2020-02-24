package me.neargroup.squadly.views.activities.account_handling_screens

import android.content.Intent
import android.os.Bundle
import kotlinx.android.synthetic.main.activity_settings_screen.*
import me.neargroup.squadly.R
import me.neargroup.squadly.utils.showToastLong
import me.neargroup.squadly.views.activities.BaseActivity
import me.neargroup.squadly.views.activities.login_steps_screens.LoginActivity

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

        log_out.setOnClickListener {
            appPreferences.clearSharedPreferences()
            val intent = Intent(this, LoginActivity::class.java)
            // set the new task and clear flags
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }

        toolbar_settings.setNavigationOnClickListener {
            onBackPressed()
        }

        /*matches_switch.isChecked = appPreferences.getStateBoolean(MATCHES)
        messages_switch.isChecked = appPreferences.getStateBoolean(MESSAGES)

        matches_switch.setOnCheckedChangeListener { _, isChecked ->
            appPreferences.saveStateBoolean(MATCHES, isChecked)
        }

        messages_switch.setOnCheckedChangeListener { _, isChecked ->
            appPreferences.saveStateBoolean(MESSAGES, isChecked)
        }*/


    }
}
