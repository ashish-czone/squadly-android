package com.czone.squadly

import android.content.Intent
import android.support.v7.app.AppCompatActivity
import android.os.Bundle
import android.support.v7.app.AlertDialog
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Button


class EnterInviteCodeScreen : AppCompatActivity() {

    private lateinit var helpButton: Button;
    private lateinit var invite_submit_btn: Button;

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_enter_invite_code_screen)

        helpButton = findViewById(R.id.invite_help_btn);
        helpButton.setOnClickListener {
            showCustomDialog();
        }

        invite_submit_btn = findViewById(R.id.invite_submit_btn);
        invite_submit_btn.setOnClickListener {
            startActivity(Intent(this, InviteCodeValid::class.java));
        }
    }

    private fun showCustomDialog() {
        //before inflating the custom alert dialog layout, we will get the current activity viewgroup
        val viewGroup = findViewById<ViewGroup>(android.R.id.content)

        //then we will inflate the custom alert dialog xml that we created
        val dialogView = LayoutInflater.from(this).inflate(R.layout.custom_dialog, viewGroup, false)



        //Now we need an AlertDialog.Builder object
        val builder = AlertDialog.Builder(this)

        //setting the view of the builder to our custom view that we already inflated
        builder.setView(dialogView)

        //finally creating the alert dialog and displaying it
        val alertDialog = builder.create()
        alertDialog.show()

        val okButton = dialogView.findViewById<Button>(R.id.buttonOk);
        okButton.setOnClickListener {
            alertDialog.dismiss()
        }
    }
}
