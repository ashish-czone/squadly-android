package com.czone.squadly.utils

import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import androidx.core.content.ContextCompat
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import android.text.*
import android.text.method.LinkMovementMethod
import android.text.style.ClickableSpan
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageButton
import android.widget.TextView
import com.czone.squadly.R

class Utils{

    companion object{

        fun getImageUrl(key:String): String{
            return "https://s3-us-west-2.amazonaws.com/ng-image/ng/profile/"+key;
        }

        fun showCustomDialog(context: AppCompatActivity, title: String, description: String) {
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

            val okButton = dialogView.findViewById<ImageButton>(R.id.buttonOk);
            okButton.setOnClickListener {
                alertDialog.dismiss()
            }
        }

        fun makeLinks(txtView: TextView, vararg links: Pair<String, View.OnClickListener>) {
            val spannableString = SpannableString(txtView.text)
            for (link in links) {
                val clickableSpan = object : ClickableSpan() {
                    override fun onClick(view: View) {
                        Selection.setSelection((view as TextView).text as Spannable, 0)
                        view.invalidate()
                        link.second.onClick(view)
                    }

                    override fun updateDrawState(ds: TextPaint) {
                        //ds.color = Color.parseColor("#5252C3");
                        ds.color = ContextCompat.getColor(txtView.context, R.color.subheading);
                        ds.isUnderlineText = false;
                    }
                }

                val startIndexOfLink = txtView.text.toString().indexOf(link.first)
                spannableString.setSpan(clickableSpan, startIndexOfLink, startIndexOfLink + link.first.length,
                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
            }
            txtView.movementMethod = LinkMovementMethod.getInstance() // without LinkMovementMethod, link can not click
            txtView.setText(spannableString, TextView.BufferType.SPANNABLE)
        }
    }
}