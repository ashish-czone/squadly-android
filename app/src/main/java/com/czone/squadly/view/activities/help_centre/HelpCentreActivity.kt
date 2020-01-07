package com.czone.squadly.view.activities.help_centre

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.LinearLayout
import com.czone.squadly.R
import com.czone.squadly.view.activities.main_activity.MainActivity
import com.czone.squadly.view.activities.my_web_view.MyWebView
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
            val intent = Intent(this, MyWebView::class.java)
            intent.putExtra("url", "http://google.com")
            startActivity(intent)
        }
        privacy_policy.setOnClickListener {
            val intent = Intent(this, MyWebView::class.java)
            intent.putExtra("url", "http://google.com")
            startActivity(intent)
        }

        about_us.setOnClickListener {
            val intent = Intent(this, MyWebView::class.java)
            intent.putExtra("url", "http://google.com")
            startActivity(intent)
        }


    }
}

