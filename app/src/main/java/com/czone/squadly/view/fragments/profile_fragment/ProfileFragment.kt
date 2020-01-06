package com.czone.squadly.view.fragments.profile_fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import android.content.Intent
import com.czone.squadly.*
import com.czone.squadly.models.User
import com.czone.squadly.utils.AppPreferences
import com.czone.squadly.view.activities.edit_your_profile.EditYourProfileScreen
import com.czone.squadly.view.activities.help_centre.HelpCentreScreen
import com.czone.squadly.view.activities.preferences_screen.PreferencesScreen
import com.czone.squadly.view.activities.settings_screen.SettingsScreen
import com.czone.squadly.view.activities.view_profile_of_partner_screen.ViewProfileOfPartnerScreen
import com.czone.squadly.utils.Utils
import com.czone.squadly.utils.capFirst
import kotlinx.android.synthetic.main.fragment_profile.*


/**
 * A placeholder fragment containing a simple view.
 */
class ProfileFragment : Fragment() {

    var user: User? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {

        return inflater.inflate(R.layout.fragment_profile, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)


        user = AppPreferences.getUser()

        AppPreferences.onPartnerFetched { partner ->
            updatePartnerUI(partner)
        }

        edit_your_profile.setOnClickListener {
            startActivity(Intent(activity, EditYourProfileScreen::class.java))
        }

        preferences.setOnClickListener {
            startActivity(Intent(activity, PreferencesScreen::class.java))
        }

        settings.setOnClickListener {
            startActivity(Intent(activity, SettingsScreen::class.java))
        }

        help_centre.setOnClickListener {
            startActivity(Intent(activity, HelpCentreScreen::class.java))
        }
        
//        Picasso.get().load(user?.userDetails?.profile_pic).into(self_avatar)
        Utils.showProfilePic(self_avatar, "profile_"+user?.userDetails?._id, user?.userDetails?.gender)
        profile1_text.text = user?.userDetails?.name
        profile1_subtext.text = ("${user?.userDetails?.age}, ${user?.userDetails?.gender?.capFirst()}")
        self_avatar.setOnClickListener {
            val intent = Intent(activity, ViewProfileOfPartnerScreen::class.java)
            intent.putExtra("selectedUserType", "self")
            startActivity(intent)
        }

        block_self.setOnClickListener {
            val intent = Intent(activity, ViewProfileOfPartnerScreen::class.java)
            intent.putExtra("selectedUserType", "self")
            startActivity(intent)

        }


    }


    private fun updatePartnerUI(partner: User){
        if(view == null){
            return
        }
        //Picasso.get().load(partner?.userDetails?.profile_pic).into(partner_account)

        Utils.showProfilePic(partner_avatar, "profile_"+partner.userDetails._id, partner.userDetails.gender)
        profile2_text.text = partner.userDetails.name
        profile2_subtext.text = ("${partner.userDetails.age}, ${partner.userDetails.gender?.capFirst()}")
        partner_avatar.setOnClickListener {
            val intent = Intent(activity, ViewProfileOfPartnerScreen::class.java)
            intent.putExtra("selectedUserType", "partner")
            startActivity(intent)
        }

        block_partner.setOnClickListener {
            val intent = Intent(activity, ViewProfileOfPartnerScreen::class.java)
            intent.putExtra("selectedUserType", "partner")
            startActivity(intent)

        }
    }



    override fun onResume() {
        super.onResume()
        user = AppPreferences.getUser()
        Utils.showProfilePic(self_avatar, "profile_"+user?.userDetails?._id, user?.userDetails?.gender)
    }


}