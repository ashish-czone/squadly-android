package com.czone.squadly.utils

import android.content.Context
import android.content.Intent
import android.content.res.Resources
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import androidx.core.content.ContextCompat
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import android.text.*
import android.text.method.LinkMovementMethod
import android.text.style.ClickableSpan
import android.util.Log
import android.util.TypedValue
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import com.czone.squadly.*
import com.czone.squadly.Models.User
import com.czone.squadly.api.ApiService
import com.czone.squadly.view.activities.home.HomeActivity
import com.czone.squadly.view.activities.invite_your_friend_screen.InviteYourFriendScreen
import com.czone.squadly.view.activities.select_gender_screen.SelectGenderScreen
import com.google.gson.JsonObject
import com.squareup.picasso.MemoryPolicy
import com.squareup.picasso.NetworkPolicy
import com.squareup.picasso.Picasso
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.Disposable
import io.reactivex.schedulers.Schedulers
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.round

class Utils {

    companion object {

        var profilePicUpdated = System.currentTimeMillis()


        fun getImageUrl(key: String): String {
//            val user = AppState.create().getUser()
//            if(key == "profile_"+user?.userDetails?._id){
//                return "https://s3-us-west-2.amazonaws.com/ng-image/ng/profile/"+key+"?t="+ profilePicUpdated;
//            }
            return "https://s3-us-west-2.amazonaws.com/ng-image/ng/profile/" + key;
        }

        fun showCustomDialog(context: AppCompatActivity, title: String, description: String) {
            //before inflating the custom alert dialog layout, we will get the current activity viewgroup
            val viewGroup = context.findViewById<ViewGroup>(android.R.id.content)

            //then we will inflate the custom alert dialog xml that we created
            val dialogView =
                LayoutInflater.from(context).inflate(R.layout.custom_dialog, viewGroup, false)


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
                spannableString.setSpan(
                    clickableSpan, startIndexOfLink, startIndexOfLink + link.first.length,
                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
                )
            }
            txtView.movementMethod =
                LinkMovementMethod.getInstance() // without LinkMovementMethod, link can not click
            txtView.setText(spannableString, TextView.BufferType.SPANNABLE)
        }


        public fun sendFCMTokenToServer(token: String) {
            val user = AppState.create().getUser()
            if (user == null) {
                return
            }
            val tokenRequest: MutableMap<String, Any?> = mutableMapOf(
                "_id" to user.userDetails._id,//is this FB userID or application's user ID
                "user_type" to "android",
                "access_token" to token
            )
            var disposable: Disposable? = null
            disposable =
                ApiService.instance.saveFcmAccessToken(tokenRequest)
                    .subscribeOn(Schedulers.io())
                    .observeOn(AndroidSchedulers.mainThread())
                    .subscribe(
                        { result -> showResult(result) },
                        { error -> showError(error.message) }
                    )
        }

        private fun showResult(result: JsonObject?) {
            // Log.i("success")
            AppState.create()
                .saveState("old_firebase_token", AppState.create().getState("firebase_token")!!)
        }

        private fun showError(error: String?) {
            Log.e("error", error)
        }

        fun calculateDistance(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
            val theta = lon1 - lon2
            var dist = Math.sin(deg2rad(lat1)) *
                    Math.sin(deg2rad(lat2)) +
                    Math.cos(deg2rad(lat1)) *
                    Math.cos(deg2rad(lat2)) *
                    Math.cos(deg2rad(theta))
            dist = Math.acos(dist)
            dist = rad2deg(dist)
            dist *= 60 * 1.1515
            return round(dist)
        }

        private fun deg2rad(deg: Double): Double {
            return (deg * Math.PI / 180.0)
        }

        private fun rad2deg(rad: Double): Double {
            return (rad * 180.0 / Math.PI)
        }

        fun redirectAfterLogin(user: User, context: Context) {
            if (user?.userDetails?.Onboarded == true) {
                if (user?.userDetails?.squad_id == null) {
                    //This screen requires the name of the match_user_id to be displayed, will need to fetch
                    val intent = Intent(context, InviteYourFriendScreen::class.java)
                    // set the new task and clear flags
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    context.startActivity(intent);
                } else {
                    val intent = Intent(context, HomeActivity::class.java)
                    // set the new task and clear flags
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    context.startActivity(intent);
                }
            } else {
                if (user?.userDetails?.squad_id == null) {
                    val intent = Intent(context, SelectGenderScreen::class.java)
                    // set the new task and clear flags
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    context.startActivity(intent);
                } else {
                    //This screen requires the name of the match_user_id to be displayed, will need to fetch
                    val intent = Intent(context, SelectGenderScreen::class.java)
                    // set the new task and clear flags
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    context.startActivity(intent);
                }

            }
        }

        fun showProfilePic(
            imageView: ImageView,
            url: String?,
            gender: String?,
            cache: Boolean = true
        ) {
            if (url == null) {
                if (gender == "MALE") {
                    imageView.setImageResource(R.drawable.boy)
                } else {
                    imageView.setImageResource(R.drawable.girl)
                }

            } else {
                var placeholder: Int
                if (gender == "MALE") {
                    placeholder = R.drawable.boy
                } else {
                    placeholder = R.drawable.girl
                }

                if (cache == false) {
                    profilePicUpdated = System.currentTimeMillis()
                }
                val newUrl = getImageUrl(url)


                Picasso
                    .get().isLoggingEnabled = true
                var requestCreator = Picasso
                    .get()

                    .load(newUrl)
                    .placeholder(placeholder)
                    .error(placeholder)

                if (cache == false) {

                    requestCreator
                        .networkPolicy(NetworkPolicy.NO_CACHE)
                        .memoryPolicy(MemoryPolicy.NO_CACHE)
                }
                //.networkPolicy(NetworkPolicy.NO_STORE)
                //.memoryPolicy(MemoryPolicy.NO_CACHE, MemoryPolicy.NO_STORE)
                requestCreator.into(imageView);
            }
        }

        fun convertLongToTime(time: Long, format: String = "dd/MM/yyyy hh:mm a"): String {
            val date = Date(time)
            val format = SimpleDateFormat(format)
            return format.format(date)
        }

        fun dpToPixels(dp: Float): Float {
            // Converts 14 dip into its equivalent px
            val dip = dp

            val px = TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP,
                dip,
                Resources.getSystem().getDisplayMetrics()
            )
            return px
        }


    }
}