package com.czone.squadly

import android.content.Intent
import android.support.v7.app.AppCompatActivity
import android.os.Bundle
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import android.support.design.widget.BottomSheetDialog
import android.support.v4.app.NavUtils
import android.widget.LinearLayout


class EditYourProfileScreen : AppCompatActivity() {

    private lateinit var partner_name: TextView;
    private lateinit var link: ImageView;

    private lateinit var bottomSheetDialog: BottomSheetDialog

    private lateinit var imageSelector:ImageView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_edit_your_profile_screen)

        partner_name = findViewById(R.id.partner_name);
        partner_name.setOnClickListener {
            startActivity(Intent(this, ViewProfileOfPartnerScreen::class.java));
        }

        link = findViewById(R.id.link);
        link.setOnClickListener {
            startActivity(Intent(this, UnpairScreen::class.java));
        }

        // using BottomSheetDialog
        val dialogView = layoutInflater.inflate(R.layout.photo_menu_bottomsheet, null)
        bottomSheetDialog = BottomSheetDialog(this)
        bottomSheetDialog.setContentView(dialogView)


        imageSelector = findViewById(R.id.image_selector)
        imageSelector.setOnClickListener {
            bottomSheetDialog.show()
        }

        val backBtn:LinearLayout = findViewById(R.id.EditProfileBackBtn)
        backBtn.setOnClickListener {

            //NavUtils.navigateUpFromSameTask(this)
            finish()
        }



    }
}
