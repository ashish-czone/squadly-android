package com.czone.squadly.utils

import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.support.v7.app.AlertDialog
import android.support.v7.app.AppCompatActivity
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import com.czone.squadly.R

class CustomDialog{

    companion object{
        fun show(context: AppCompatActivity, title: String, description: String) {
            //before inflating the custom alert dialog layout, we will get the current activity viewgroup
            val viewGroup = context.findViewById<ViewGroup>(android.R.id.content)

            //then we will inflate the custom alert dialog xml that we created
            val dialogView = LayoutInflater.from(context).inflate(R.layout.custom_dialog, viewGroup, false)



            //Now we need an AlertDialog.Builder object
            val builder = AlertDialog.Builder(context)

            //setting the view of the builder to our custom view that we already inflated
            builder.setView(dialogView)

            //finally creating the alert dialog and displaying it
            val alertDialog = builder.create()
            alertDialog.window.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT));
            val txtView = dialogView.findViewById<TextView>(R.id.title);
            txtView?.text = title
            val txtView1 = dialogView.findViewById<TextView>(R.id.description);
            txtView1?.text = description

            alertDialog.show()

            val okButton = dialogView.findViewById<Button>(R.id.buttonOk);
            okButton.setOnClickListener {
                alertDialog.dismiss()
            }
        }
    }
}