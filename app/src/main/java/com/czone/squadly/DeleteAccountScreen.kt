package com.czone.squadly

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.View
import android.widget.RadioButton

class  DeleteAccountScreen : AppCompatActivity() {

    private lateinit var button1: RadioButton;
    private lateinit var button2: RadioButton;
    private lateinit var button3: RadioButton;
    private lateinit var button4: RadioButton;
    private lateinit var button5: RadioButton;
    private lateinit var button6: RadioButton;


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_delete_account_screen)

        button1 = findViewById(R.id.radioButtonDelete1);
        button2 = findViewById(R.id.radioButtonDelete2);
        button3 = findViewById(R.id.radioButtonDelete3);
        button4 = findViewById(R.id.radioButtonDelete4);
        button5 = findViewById(R.id.radioButtonDelete5);
        button6 = findViewById(R.id.radioButtonDelete6);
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
        button5.setOnClickListener {
            selectRadio(it)
        }
        button6.setOnClickListener {
            selectRadio(it)
        }
    }
    fun selectRadio(btn: View){
        button1.isChecked = false
        button2.isChecked = false
        button3.isChecked = false
        button4.isChecked = false
        button5.isChecked = false
        button6.isChecked = false
        (btn as RadioButton).isChecked = true
    }
}
