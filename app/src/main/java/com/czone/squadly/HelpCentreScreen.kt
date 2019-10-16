package com.czone.squadly

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.LinearLayout

class HelpCentreScreen : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_help_centre_screen)

        var backBtn:LinearLayout = findViewById(R.id.HelpBackBtn)
        backBtn.setOnClickListener {
            finish()
        }
    }
}
