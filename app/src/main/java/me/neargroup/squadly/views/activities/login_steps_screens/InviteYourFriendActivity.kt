package me.neargroup.squadly.views.activities.login_steps_screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.*
import kotlinx.android.synthetic.main.activity_invite_your_friend_screen.*
import me.neargroup.squadly.R
import me.neargroup.squadly.utils.AppConstants.IS_MATCH_ID
import me.neargroup.squadly.utils.AppConstants.NO_MATCH_ID
import me.neargroup.squadly.views.activities.BaseActivity


// this screen is discarded for now
class InviteYourFriendActivity : BaseActivity() {

    private var inviteCode: String = ""


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_invite_your_friend_screen)
        handlingFireStoreUpdate(this@InviteYourFriendActivity)
        val user = appPreferences.getUser()
        appPreferences.saveState(IS_MATCH_ID, NO_MATCH_ID)
        if (user != null) {
            inviteCode = user.userDetails.inviteCode.toString()
           // fireStoreViewModel.registerWithFireStore(user.userDetails._id)
        }

        invite_code.text = user?.userDetails?.inviteCode ?: ""

        already_have_code_btn.setOnClickListener {
            appPreferences.saveState("invite_code", inviteCode)
            startActivity(Intent(this, EnterInviteCodeActivity::class.java))
            fireStoreViewModel.firebaseAnalytics("Selected_IhaveInviteCode")
        }

        tap_to_copy.setOnClickListener {
            val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            val clip: ClipData = ClipData.newPlainText("simple_text", inviteCode)
            clipboard.setPrimaryClip(clip)
            Toast.makeText(applicationContext, "Copied!", Toast.LENGTH_SHORT)
                .show()
        }

        invite_friend_btn.setOnClickListener {
            val sendIntent: Intent = Intent().apply {
                action = Intent.ACTION_SEND
                putExtra(
                    Intent.EXTRA_TEXT,
                    "Be my partner on Squadly and let's find interesting people to hang out with, download the app here:\n" +
                            "https://play.google.com/store/apps/details?id=me.neargroup.squadly\n" +
                            "Sign up using my invite code: $inviteCode and let's get started!"
                )
                type = "text/plain"
            }
            fireStoreViewModel.firebaseAnalytics("Selected_Invite_FriendPartner")
            val shareIntent = Intent.createChooser(sendIntent, null)
            startActivity(shareIntent)
        }

    }

    override fun onResume() {
        super.onResume()
        if (appPreferences.getUser() != null) {
            fireStoreViewModel.registerWithFireStore(appPreferences.getUser()?.userDetails?._id!!)
        }
    }
}
