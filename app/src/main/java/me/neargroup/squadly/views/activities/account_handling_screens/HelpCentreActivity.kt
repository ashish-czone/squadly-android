package me.neargroup.squadly.views.activities.account_handling_screens

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import me.neargroup.squadly.R
import me.neargroup.squadly.views.activities.starting_screens.MainActivity
import me.neargroup.squadly.views.activities.MyWebViewActivity
import kotlinx.android.synthetic.main.activity_help_centre_screen.*

class HelpCentreActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_help_centre_screen)

        toolbar_help.setOnClickListener {
            onBackPressed()
        }

        tutorial.setOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            intent.putExtra("via", "helpScreen")
            startActivity(intent)
        }

        terms.setOnClickListener {
            val intent = Intent(this, MyWebViewActivity::class.java)
            intent.putExtra("url", "http://squadly.me/t_c.html")
            startActivity(intent)
        }
        privacy_policy.setOnClickListener {
            val intent = Intent(this, MyWebViewActivity::class.java)
            intent.putExtra("url", "https://squadly.me/privacy_policy.html")
            startActivity(intent)
        }

        about_us.setOnClickListener {
            val intent = Intent(this, MyWebViewActivity::class.java)
            intent.putExtra("url", "https://www.facebook.com/Squadly.Me/")
            startActivity(intent)
        }


    }
}

