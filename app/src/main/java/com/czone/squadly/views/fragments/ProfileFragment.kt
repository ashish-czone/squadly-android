package com.czone.squadly.views.fragments

import android.app.Activity
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.content.Intent
import android.content.res.Resources
import com.czone.squadly.*
import com.czone.squadly.response_models.user_response.UserResponseModel
import com.czone.squadly.utils.AppConstants.EDIT_PROFILE_REQUEST
import com.czone.squadly.utils.AppConstants.PARTNER
import com.czone.squadly.utils.AppConstants.SELF
import com.czone.squadly.views.activities.account_handling_screens.EditYourProfileActivity
import com.czone.squadly.views.activities.account_handling_screens.HelpCentreActivity
import com.czone.squadly.views.activities.account_handling_screens.PreferencesActivity
import com.czone.squadly.views.activities.account_handling_screens.SettingsActivity
import com.czone.squadly.views.activities.account_handling_screens.ViewProfileOfPartnerActivity
import com.czone.squadly.utils.Utils
import com.czone.squadly.utils.capFirst
import com.czone.squadly.utils.getCurrentTime
import kotlinx.android.synthetic.main.fragment_profile.*


/**
 * A placeholder fragment containing a simple view.
 */
class ProfileFragment : BaseFragment() {

    var user: UserResponseModel? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {

        return inflater.inflate(R.layout.fragment_profile, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)


        user = appPreferences.getUser()
        val width = Resources.getSystem().displayMetrics.widthPixels
        val height = width / 5
        layout_names.layoutParams.height = height - 1
        layout_names.layoutParams.width = width - 5


        appPreferences.onPartnerFetched { partner ->
            updatePartnerUI(partner)
        }

        edit_your_profile.setOnClickListener {
            startActivityForResult(
                Intent(activity, EditYourProfileActivity::class.java),
                EDIT_PROFILE_REQUEST
            )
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

        Utils.showProfilePic(
            self_avatar,
            "profile_" + user?.userDetails?._id,
            user?.userDetails?.gender,
            user?.getCurrentTime()
        )
        profile1_text.text = user?.userDetails?.firstName
        profile1_subtext.text =
            ("${user?.userDetails?.age}, ${user?.userDetails?.gender?.capFirst()}")
        self_avatar.setOnClickListener { toProfileActivity(SELF) }

        block_self.setOnClickListener { toProfileActivity(SELF) }
    }


    private fun updatePartnerUI(partner: UserResponseModel) {
        if (view == null) {
            return
        }

        Utils.showProfilePic(
            partner_avatar,
            partner.userDetails.profilePic,
            partner.userDetails.gender,
            partner.getCurrentTime()
        )
        profile2_text.text = partner.userDetails.firstName
        profile2_subtext.text =
            ("${partner.userDetails.age}, ${partner.userDetails.gender?.capFirst()}")
        partner_avatar.setOnClickListener { toProfileActivity(PARTNER) }

        block_partner.setOnClickListener { toProfileActivity(PARTNER) }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode == Activity.RESULT_OK && requestCode == EDIT_PROFILE_REQUEST) {
            user = appPreferences.getUser()
            Utils.showProfilePic(
                self_avatar,
                user?.userDetails?.profilePic,
                user?.userDetails?.gender,
                user?.getCurrentTime())
        }
    }


    private fun toProfileActivity(type: String) {
        val intent = Intent(activity, ViewProfileOfPartnerActivity::class.java)
        intent.putExtra("selectedUserType", type)
        startActivityForResult(intent, EDIT_PROFILE_REQUEST)
    }

}