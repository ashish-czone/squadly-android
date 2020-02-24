package me.neargroup.squadly.utils

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import androidx.core.content.ContextCompat
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import android.text.*
import android.text.method.LinkMovementMethod
import android.text.style.ClickableSpan
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.bumptech.glide.request.RequestOptions
import com.bumptech.glide.signature.ObjectKey
import me.neargroup.squadly.*
import me.neargroup.squadly.response_models.user_response.UserResponseModel
import me.neargroup.squadly.views.activities.starting_screens.HomeActivity
import me.neargroup.squadly.views.activities.login_steps_screens.InviteYourFriendActivity
import me.neargroup.squadly.views.activities.login_steps_screens.SelectGenderActivity
import kotlin.math.*


object Utils {

    private fun getOriginalImageUrl(key: String) =
        "https://ng-image.s3-us-west-2.amazonaws.com/ng/profile/$key"


    private fun getThumbnailImageUrl(key: String) =
        "https://ng-image.s3-us-west-2.amazonaws.com/ng/thumb/50_50_$key"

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
        alertDialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        val txtView = dialogView.findViewById<TextView>(R.id.title)
        txtView?.text = title
        val txtView1 = dialogView.findViewById<TextView>(R.id.description)
        txtView1?.text = description

        alertDialog.show()

        val okButton = dialogView.findViewById<ImageButton>(R.id.buttonOk)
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
                    //ds.color = Color.parseColor("#5252C3")
                    ds.color = ContextCompat.getColor(txtView.context, R.color.subheading)
                    ds.isUnderlineText = false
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


    fun calculateDistance(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Int {
        val theta = lon1 - lon2
        var dist = sin(deg2rad(lat1)) *
                sin(deg2rad(lat2)) +
                cos(deg2rad(lat1)) *
                cos(deg2rad(lat2)) *
                cos(deg2rad(theta))
        dist = acos(dist)
        dist = rad2deg(dist)
        dist *= 60 * 1.1515
        return dist.roundToInt()
    }

    private fun deg2rad(deg: Double) = (deg * Math.PI / 180.0)
    private fun rad2deg(rad: Double) = (rad * 180.0 / Math.PI)


    fun redirectAfterLogin(user: UserResponseModel, context: Context) {
        val intent = if (user.userDetails.onboarded!!) {
            if (user.userDetails.squadId == null) {
                //This screen requires the name of the match_user_id to be displayed, will need to fetch
                Intent(context, InviteYourFriendActivity::class.java)
            } else {
                // all requirements full filled
                Intent(context, HomeActivity::class.java)
            }
        } else {
            // we have to complete profile
            Intent(context, SelectGenderActivity::class.java)
        }
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        context.startActivity(intent)
    }


    fun showProfilePic(
        imageView: ImageView,
        url: String?,
        gender: String?,
        currentTime: String? = null,
        isThumb: Boolean = false
    ) {
        currentTime?.let {
            System.currentTimeMillis().toString()
        }
        val cT = currentTime ?: System.currentTimeMillis().toString()
        val placeholder =
            if (gender == "MALE") R.drawable.male_placeholder else R.drawable.female_placeholder

        if (url == null) {
            imageView.setImageResource(placeholder)
        } else {
            val originalUrl = getOriginalImageUrl(url)
            val thumbnailUrl = getThumbnailImageUrl(url)

            var requestOptions = RequestOptions()  // get signature from updated constants
            requestOptions = when {
                currentTime != null -> {
                    requestOptions
                        .diskCacheStrategy(DiskCacheStrategy.ALL) // save as per updated time
                        .signature(ObjectKey(cT))
                }
                else -> requestOptions
                    .diskCacheStrategy(DiskCacheStrategy.NONE)
                    .skipMemoryCache(
                    true
                )
            }

            if (isThumb)
                Glide.with(imageView.context)
                    .load(thumbnailUrl)
                    .placeholder(placeholder)
                    .apply(requestOptions)
                    .into(imageView)
            else
                Glide.with(imageView.context)
                    .load(originalUrl).thumbnail(
                        Glide.with(imageView.context).load(
                            thumbnailUrl
                        ).apply(requestOptions)
                    ).placeholder(placeholder)
                    .apply(requestOptions)
                    .into(imageView)

        }
    }

}