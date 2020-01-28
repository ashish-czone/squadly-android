package com.czone.squadly.utils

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
import com.czone.squadly.*
import com.czone.squadly.response_models.user_response.UserResponseModel
import com.czone.squadly.views.activities.starting_screens.HomeActivity
import com.czone.squadly.views.activities.login_steps_screens.InviteYourFriendActivity
import com.czone.squadly.views.activities.login_steps_screens.SelectGenderActivity
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.acos
import kotlin.math.cos
import kotlin.math.round
import kotlin.math.sin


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


    /*fun sendFCMTokenToServer(token: String) {
        val user = AppPreferences.getUser() ?: return
        val tokenRequest: MutableMap<String, Any?> = mutableMapOf(
            "_id" to user.userDetails._id,//is this FB userID or application's user ID
            "user_type" to "android",
            "access_token" to token
        )

        ApiService.instance.saveFcmAccessToken(tokenRequest)
            .subscribeOn(Schedulers.io())
            .observeOn(AndroidSchedulers.mainThread())
            .subscribe(
                { result -> showResult(result, token) },
                { error -> showError(error.message) }
            )
    }*/


    fun calculateDistance(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val theta = lon1 - lon2
        var dist = sin(deg2rad(lat1)) *
                sin(deg2rad(lat2)) +
                cos(deg2rad(lat1)) *
                cos(deg2rad(lat2)) *
                cos(deg2rad(theta))
        dist = acos(dist)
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
                else -> requestOptions.diskCacheStrategy(DiskCacheStrategy.NONE).skipMemoryCache(true)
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


            /*Picasso.get().isLoggingEnabled = true
            val requestCreator = Picasso
                .get()
                .load(placeHolderUrl)
                .placeholder(placeholder)
                .error(placeholder)

            if (!cache) {
                requestCreator
                    .networkPolicy(NetworkPolicy.NO_CACHE)
                    .memoryPolicy(MemoryPolicy.NO_CACHE)
            }
            //.networkPolicy(NetworkPolicy.NO_STORE)
            //.memoryPolicy(MemoryPolicy.NO_CACHE, MemoryPolicy.NO_STORE)
            requestCreator.into(imageView, object : Callback {
                override fun onSuccess() {
                    Picasso.get()
                        .load(originalUrl)
                        .placeholder(placeholder)
                        .into(imageView)
                }

                override fun onError(e: Exception?) {
                }

            })*/


        }
    }

    fun convertLongToTime(time: Long, formatString: String = "dd/MM/yyyy hh:mm a"): String {
        val date = Date(time)
        val format = SimpleDateFormat(formatString, Locale.UK)
        return format.format(date)
    }

    /*fun dpToPixels(dp: Float): Float {
        // Converts 14 dip into its equivalent px

        return TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            dp,
            Resources.getSystem().displayMetrics
        )
    }*/
}