package com.czone.squadly

import android.content.Intent
import android.graphics.Color
import android.support.v7.app.AppCompatActivity
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import org.w3c.dom.Text

class SearchingForScreen : AppCompatActivity() {

    private lateinit var searchingForBtn: Button;

    private var options: ArrayList<LinearLayout> = ArrayList();

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_searching_for_screen)

        searchingForBtn = findViewById<Button>(R.id.searching_for_submit);
        searchingForBtn.setOnClickListener {
            startActivity(Intent(this, TurnOnLocationScreen::class.java));
        }

        val option1:LinearLayout = findViewById(R.id.option_date)
        option1.setOnClickListener {
            onOptionClicked(it)
        }

        options.add(option1)

        val option2:LinearLayout = findViewById(R.id.option_platonic)
        option2.setOnClickListener {
            onOptionClicked(it)
        }

        options.add(option2)

        val option3:LinearLayout = findViewById(R.id.option_couple_friends)
        option3.setOnClickListener {
            onOptionClicked(it)
        }

        options.add(option3)

        val option4:LinearLayout = findViewById(R.id.option_couple_kids)
        option4.setOnClickListener {
            onOptionClicked(it)
        }

        options.add(option4)

    }

    fun onOptionClicked(view: View){
        options.forEach {
            it.isSelected = false
            var txt1: TextView = it.getChildAt(0) as TextView;
            txt1.setTextColor(Color.parseColor("#000000"))
            var txt2: TextView = it.getChildAt(1) as TextView;
            txt2.setTextColor(Color.parseColor("#000000"))
        }
        searchingForBtn.isEnabled = true
        view.isSelected = true
        var lay:LinearLayout = view as LinearLayout;
        var txt1: TextView = lay.getChildAt(0) as TextView;
        txt1.setTextColor(Color.parseColor("#FFFFFF"))
        var txt2: TextView = lay.getChildAt(1) as TextView;
        txt2.setTextColor(Color.parseColor("#FFFFFF"))
    }

}
