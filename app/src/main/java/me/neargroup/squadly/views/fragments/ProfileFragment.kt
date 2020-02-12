package me.neargroup.squadly.views.fragments

import android.app.Activity
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.content.Intent
import android.content.res.Resources
import me.neargroup.squadly.*
import me.neargroup.squadly.response_models.user_response.UserResponseModel
import me.neargroup.squadly.utils.AppConstants.EDIT_PROFILE_REQUEST
import me.neargroup.squadly.utils.AppConstants.PARTNER
import me.neargroup.squadly.utils.AppConstants.SELF
import me.neargroup.squadly.views.activities.account_handling_screens.EditYourProfileActivity
import me.neargroup.squadly.views.activities.account_handling_screens.HelpCentreActivity
import me.neargroup.squadly.views.activities.account_handling_screens.PreferencesActivity
import me.neargroup.squadly.views.activities.account_handling_screens.SettingsActivity
import me.neargroup.squadly.views.activities.account_handling_screens.ViewProfileOfPartnerActivity
import me.neargroup.squadly.utils.Utils
import me.neargroup.squadly.utils.capFirst
import me.neargroup.squadly.utils.getCurrentTime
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