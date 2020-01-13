package com.czone.squadly.view.activities.invite_your_friend_screen

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.*
import com.czone.squadly.R
import com.czone.squadly.utils.AppPreferences
import com.czone.squadly.view.activities.BaseActivity
import com.czone.squadly.view.activities.enter_invite_code.EnterInviteCodeActivity
import kotlinx.android.synthetic.main.activity_invite_your_friend_screen.*


// this screen is discarded for now
class InviteYourFriendActivity : BaseActivity() {

    private var inviteCode: String = ""


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_invite_your_friend_screen)
        handlingFireStoreUpdate(this@InviteYourFriendActivity)
        val user = AppPreferences.getUser()
        if (user != null) {
            inviteCode = user.userDetails.invite_code
           // fireStoreViewModel?.registerWithFireStore(user.userDetails._id)
        }

        invite_code.text = user?.userDetails?.invite_code ?: ""

        already_have_code_btn.setOnClickListener {
            AppPreferences.saveState("invite_code", inviteCode)
            startActivity(Intent(this, EnterInviteCodeActivity::class.java))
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
                    "Be my partner on Squadly and let's find interesting people to hang out with, download the app here: <link>\n" +
                            "Sign up using my invite code: $inviteCode and let's get started!"
                )
                type = "text/plain"
            }

            val shareIntent = Intent.createChooser(sendIntent, null)
            startActivity(shareIntent)
        }

    }

    override fun onResume() {
        super.onResume()
        if (AppPreferences.getUser() != null) {
            fireStoreViewModel?.registerWithFireStore(AppPreferences.getUser()?.userDetails?._id!!)
        }
    }

    override fun onPause() {
        super.onPause()
        fireStoreViewModel?.isSquadListener?.remove()
    }
}
