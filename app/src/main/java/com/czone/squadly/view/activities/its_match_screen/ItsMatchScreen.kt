package com.czone.squadly.view.activities.its_match_screen

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import com.czone.squadly.Models.Squad
import com.czone.squadly.Models.SquadMessage
import com.czone.squadly.Models.SquadMessageUser
import com.czone.squadly.R
import com.czone.squadly.api.ApiService
import com.czone.squadly.view.activities.conversation.ConversationScreen
import com.czone.squadly.view.activities.home.HomeActivity
import com.czone.squadly.utils.AppState
import com.czone.squadly.utils.Utils
import kotlinx.android.synthetic.main.activity_its_match_screen.*

class ItsMatchScreen : AppCompatActivity() {

    companion object{
        lateinit var squad: Squad
        lateinit var roomId: String
    }

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_its_match_screen)
//        Utils.showProfilePic(match_squad_user1, "profile_105065694296362", "MALE")
//        Utils.showProfilePic(match_squad_user2, "profile_105065694296362", "MALE")
//        Utils.showProfilePic(home_squad_user1, "profile_105065694296362", "MALE")
//        Utils.showProfilePic(home_squad_user2, "profile_105065694296362", "MALE")
//
//        return
        Utils.showProfilePic(match_squad_user1, "profile_"+squad.user1.userDetails._id, squad.user1.userDetails.gender)
        Utils.showProfilePic(match_squad_user2, "profile_"+squad.user2.userDetails._id, squad.user2.userDetails.gender)

        val user = AppState.create().getUser()
        Utils.showProfilePic(home_squad_user1, "profile_"+user!!.userDetails._id, user!!.userDetails.gender)

        ApiService.instance.onPartnerFetched { partner ->
            Utils.showProfilePic(home_squad_user2, "profile_"+partner!!.userDetails._id, partner!!.userDetails.gender)
        }


        conversation_btn.setOnClickListener {
            var squadMessage = SquadMessage(
                "",
                roomId,
                squad._id.oid,
                SquadMessageUser(
                    squad.user1.userDetails.gender!!,
                    squad.user1.userDetails.name,
                    squad.user1.userDetails._id
                ),
                SquadMessageUser(
                    squad.user2.userDetails.gender!!,
                    squad.user2.userDetails.name,
                    squad.user2.userDetails._id
                )
            )
            ConversationScreen.squad = squadMessage
            val intent = Intent(applicationContext, ConversationScreen::class.java)
            ConversationScreen.viaItsMatchScreen = true
            startActivity(intent)
        }
        match_screen_back_btn.setOnClickListener {
            val intent = Intent(this, HomeActivity::class.java)
            startActivity(intent)
        }
    }

    override fun onBackPressed() {
        super.onBackPressed()
        val intent = Intent(this, HomeActivity::class.java)
        startActivity(intent)

    }

}
