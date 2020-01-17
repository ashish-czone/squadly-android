package com.czone.squadly.view.fragments.profile_fragment

import android.app.Activity
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import android.content.Intent
import android.content.res.Resources
import com.czone.squadly.*
import com.czone.squadly.response_models.user_response_model.UserResponseModel
import com.czone.squadly.utils.AppConstants
import com.czone.squadly.utils.AppConstants.EDIT_PROFILE_REQUEST
import com.czone.squadly.utils.AppPreferences
import com.czone.squadly.view.activities.edit_your_profile.EditYourProfileActivity
import com.czone.squadly.view.activities.help_centre.HelpCentreActivity
import com.czone.squadly.view.activities.preferences_screen.PreferencesActivity
import com.czone.squadly.view.activities.settings_screen.SettingsActivity
import com.czone.squadly.view.activities.view_profile_of_partner_screen.ViewProfileOfPartnerActivity
import com.czone.squadly.utils.Utils
import com.czone.squadly.utils.capFirst
import kotlinx.android.synthetic.main.fragment_profile.*


/**
 * A placeholder fragment containing a simple view.
 */
class ProfileFragment : Fragment() {

    var user: UserResponseModel? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {

        return inflater.inflate(R.layout.fragment_profile, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)


        user = AppPreferences.getUser()
        val width = Resources.getSystem().displayMetrics.widthPixels
        val height = width / 5
        layout_names.layoutParams.height = height - 1
        layout_names.layoutParams.width = width - 5


        AppPreferences.onPartnerFetched { partner ->
            updatePartnerUI(partner)
        }

        edit_your_profile.setOnClickListener {
            startActivityForResult(Intent(activity, EditYourProfileActivity::class.java),EDIT_PROFILE_REQUEST)
        }

        preferences.setOnClickListener {
            startActivity(Intent(activity, PreferencesActivity::class.java))
        }

        settings.setOnClickListener {
            startActivity(Intent(activity, SettingsActivity::class.java))
        }

        help_centre.setOnClickListener {
            startActivity(Intent(activity, HelpCentreActivity::class.java))
        }

//        Picasso.get().load(user?.userDetails?.profile_pic).into(self_avatar)
        Utils.showProfilePic(
            self_avatar,
            "profile_" + user?.userDetails?._id,
            user?.userDetails?.gender
        )
        profile1_text.text = user?.userDetails?.name
        profile1_subtext.text =
            ("${user?.userDetails?.age}, ${user?.userDetails?.gender?.capFirst()}")
        self_avatar.setOnClickListener {
            val intent = Intent(activity, ViewProfileOfPartnerActivity::class.java)
            intent.putExtra("selectedUserType", "self")
            startActivity(intent)
        }

        block_self.setOnClickListener {
            val intent = Intent(activity, ViewProfileOfPartnerActivity::class.java)
            intent.putExtra("selectedUserType", "self")
            startActivity(intent)

        }


    }


    private fun updatePartnerUI(partner: UserResponseModel) {
        if (view == null) {
            return
        }
        //Picasso.get().load(partner?.userDetails?.profile_pic).into(partner_account)

        Utils.showProfilePic(
            partner_avatar,
            "profile_" + partner.userDetails._id,
            partner.userDetails.gender
        )
        profile2_text.text = partner.userDetails.name
        profile2_subtext.text =
            ("${partner.userDetails.age}, ${partner.userDetails.gender?.capFirst()}")
        partner_avatar.setOnClickListener {
            val intent = Intent(activity, ViewProfileOfPartnerActivity::class.java)
            intent.putExtra("selectedUserType", "partner")
            startActivity(intent)
        }

        block_partner.setOnClickListener {
            val intent = Intent(activity, ViewProfileOfPartnerActivity::class.java)
            intent.putExtra("selectedUserType", "partner")
            startActivity(intent)

        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if(resultCode == Activity.RESULT_OK && requestCode == EDIT_PROFILE_REQUEST){
            user = AppPreferences.getUser()
            Utils.showProfilePic(
                self_avatar,
                "profile_" + user?.userDetails?._id,
                user?.userDetails?.gender
            )
        }
    }



}