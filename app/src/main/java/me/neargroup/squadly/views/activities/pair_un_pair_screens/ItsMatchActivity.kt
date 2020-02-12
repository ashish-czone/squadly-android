package me.neargroup.squadly.views.activities.pair_un_pair_screens

import android.content.Intent
import android.os.Bundle
import kotlinx.android.synthetic.main.activity_its_match_screen.*
import me.neargroup.squadly.R
import me.neargroup.squadly.views.activities.ConversationActivity
import me.neargroup.squadly.utils.Utils
import me.neargroup.squadly.utils.getCurrentTime
import me.neargroup.squadly.views.activities.BaseActivity

class ItsMatchActivity : BaseActivity() {


    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_its_match_screen)
        val extras = intent.extras

//        return
        Utils.showProfilePic(
            match_squad_user1,
            "profile_" + extras?.getString("user1_id"),
            extras?.getString("user1_gender")
        )
        Utils.showProfilePic(
            match_squad_user2,
            "profile_" + extras?.getString("user2_id"),
            extras?.getString("user2_gender")
        )

        val user = appPreferences.getUser()
        Utils.showProfilePic(
            home_squad_user1,
            "profile_" + user!!.userDetails._id,
            user.userDetails.gender,
            user.getCurrentTime()
        )

        appPreferences.onPartnerFetched { partner ->
            Utils.showProfilePic(
                home_squad_user2,
                "profile_" + partner.userDetails._id,
                partner.userDetails.gender,
                partner.getCurrentTime()
            )
        }


        conversation_btn.setOnClickListener {
            //ConversationActivity.squad = squadMessage
            val intent = Intent(applicationContext, ConversationActivity::class.java)
            intent.putExtra("via_match_screen", true)
            intent.putExtra("match_id", extras?.getString("match_id"))
            startActivity(intent)
            finish()
        }
        match_screen_back_btn.setOnClickListener {
            onBackPressed()
        }
    }

    /*override fun onBackPressed() {
        super.onBackPressed()
        *//*val intent = Intent(this,HomeActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()*//*
    }*/

}
