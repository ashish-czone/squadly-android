package com.czone.squadly

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.RadioButton

class PauseAccountScreen : AppCompatActivity() {

    private lateinit var button1:RadioButton;
    private lateinit var button2:RadioButton;
    private lateinit var button3:RadioButton;
    private lateinit var button4:RadioButton;


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pause_account_screen)

        button1 = findViewById(R.id.radioButton1);
        button2 = findViewById(R.id.radioButton2);
        button3 = findViewById(R.id.radioButton3);
        button4 = findViewById(R.id.radioButton4);
        button1.setOnClickListener {
            selectRadio(it)
        }
        button2.setOnClickListener {
            selectRadio(it)
        }
        button3.setOnClickListener {
            selectRadio(it)
        }
        button4.setOnClickListener {
            selectRadio(it)
        }
    }

    fun selectRadio(btn: View){
        button1.isChecked = false
        button2.isChecked = false
        button3.isChecked = false
        button4.isChecked = false
        (btn as RadioButton).isChecked = true
    }


}
