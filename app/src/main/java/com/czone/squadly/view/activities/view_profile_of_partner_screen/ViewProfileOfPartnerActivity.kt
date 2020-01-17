package com.czone.squadly.view.activities.view_profile_of_partner_screen

import android.annotation.SuppressLint
import android.app.Activity
import android.os.Bundle
import android.content.Intent
import android.content.res.Resources
import android.graphics.Color
import android.util.Log
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.Toast
import androidx.lifecycle.Observer
import androidx.viewpager2.widget.ViewPager2
import com.czone.squadly.response_models.user_response_model.UserResponseModel
import com.czone.squadly.R
import com.czone.squadly.adapters.SliderAdapter
import com.czone.squadly.utils.AppConstants.EDIT_PROFILE_REQUEST
import com.czone.squadly.utils.AppConstants.partner
import com.czone.squadly.utils.AppConstants.self
import com.czone.squadly.utils.AppPreferences
import com.czone.squadly.view.activities.edit_your_profile.EditYourProfileActivity
import com.czone.squadly.utils.Utils
import com.czone.squadly.utils.capFirst
import com.czone.squadly.utils.showToastLong
import com.czone.squadly.view.activities.BaseActivity
import com.google.gson.Gson
import com.google.gson.JsonObject
import kotlinx.android.synthetic.main.activity_view_profile_of_partner_screen.*

class ViewProfileOfPartnerActivity : BaseActivity() {

    var user: UserResponseModel? = null

    private var selectedUserType: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_view_profile_of_partner_screen)
        user = AppPreferences.getUser()
        handlingResponse()
//        setContentView(R.layout.activity_view_profile_of_partner_screen)

//        self_account = findViewById(R.id.self_avatar)
//        Picasso.get().load(user?.userDetails?.profile_pic).into(self_account)
//        profile1_text.text = user?.userDetails?.name
//        profile1_subtext.text = "${user?.userDetails?.age}, ${user?.userDetails?.gender}"
//        self_account.setOnClickListener {
//
//        }


        val width = Resources.getSystem().displayMetrics.widthPixels
        val height = width / 5
        layout_names.layoutParams.height = height - 1
        layout_names.layoutParams.width = width - 5

        profile1_text.text = user?.userDetails?.name
        profile1_subtext.text =
            ("${user?.userDetails?.age}, ${user?.userDetails?.gender?.capFirst()}")


        AppPreferences.onPartnerFetched { partner ->
            profile2_text.text = partner.userDetails.name
            profile2_subtext.text =
                ("${partner.userDetails.age}, ${partner.userDetails.gender?.capFirst()}")
            if (selectedUserType != self) {
                viewUser(partner)
            }
        }

        selectedUserType = intent.getStringExtra("selectedUserType")
        if (selectedUserType == self) {
            viewUser(user!!)

        }
        toggleHighlighted(selectedUserType!!)
        block_self.setOnClickListener {
            viewUser(user!!)
            toggleHighlighted(self)
        }
        block_partner.setOnClickListener {
            AppPreferences.onPartnerFetched { partner ->
                viewUser(partner)
            }
            toggleHighlighted(partner)
        }


        val request: MutableMap<String, Any?> = mutableMapOf(
            "_id" to user?.userDetails?.matchUserId
        )

        /*disposable =
            ApiService.instance.getProfile(request)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(
                    { result -> showResult(result) },
                    { error -> showError(error.message) }
                )*/
        baseViewModel?.getProfileDetails(request)
        toolbar_profile_partner.setNavigationOnClickListener {
            onBackPressed()
        }


        fab_edit.setOnClickListener {
            startActivityForResult(
                Intent(this, EditYourProfileActivity::class.java),
                EDIT_PROFILE_REQUEST
            )

        }


//        self_account = findViewById(R.id.self_avatar)
//        Picasso.get().load(user?.userDetails?.profile_pic).into(self_account)
//        profile1_text.text = user?.userDetails?.name
//        profile1_subtext.text = "${user?.userDetails?.age}, ${user?.userDetails?.gender}"
//        self_account.setOnClickListener {
//
//        }
    }

    private fun handlingResponse() {
        baseViewModel?.getResponse()?.observe(this, Observer { response ->
            baseViewModel?.hideProgressDialog()
            if (response.success) showResult(response.data!!)
            else if (response.error) showError(response.errorMessage!!)
        })
    }


    private fun toggleHighlighted(type: String) {
        if (type == self) {
            profile1_text.setTextColor(Color.parseColor("#333333"))
            profile1_subtext.setTextColor(Color.parseColor("#333333"))
            profile2_text.setTextColor(Color.parseColor("#C8CDD2"))
            profile2_subtext.setTextColor(Color.parseColor("#C8CDD2"))
            fab_edit.show()
        } else {
            profile1_text.setTextColor(Color.parseColor("#C8CDD2"))
            profile1_subtext.setTextColor(Color.parseColor("#C8CDD2"))
            profile2_text.setTextColor(Color.parseColor("#333333"))
            profile2_subtext.setTextColor(Color.parseColor("#333333"))
            fab_edit.hide()
        }
    }


    private fun showSlider(user: UserResponseModel) {
        if (user.userDetails.images.count() > 1) {

            for (i in 0 until profilepic_indicator.childCount) {
                if (i < user.userDetails.images.count()) {
                    profilepic_indicator.getChildAt(i).visibility = View.VISIBLE
                } else {
                    profilepic_indicator.getChildAt(i).visibility = View.GONE
                }

            }
            val lastImage =
                (profilepic_indicator.getChildAt(user.userDetails.images.count() - 1) as ImageView)
            val lp = lastImage.layoutParams as ViewGroup.MarginLayoutParams
            lp.setMargins(0, 0, 0, 0)
            lastImage.layoutParams = lp
            lastImage.requestLayout()
            profilepic_indicator.visibility = View.VISIBLE
        } else {
            profilepic_indicator.visibility = View.GONE
        }

        val adapter2 =
            SliderAdapter(
                user.userDetails.images,
                null,
                user.userDetails.gender!!
            )
        profilepic.adapter = adapter2

        profilepic.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            //override method(s) what you need it
            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)
                for (i in 0 until user.userDetails.images.count()) {
                    if (i == position) {
                        (profilepic_indicator.getChildAt(i) as ImageView).setImageResource(R.drawable.white_dot)
                    } else {
                        (profilepic_indicator.getChildAt(i) as ImageView).setImageResource(R.drawable.white_dot_25)
                    }

                }
            }

        })
    }


    private fun viewUser(displayUser: UserResponseModel) {
//        Picasso.get().load(displayUser?.userDetails?.profile_pic).into(profilepic)
        //Utils.showProfilePic(profilepic, displayUser?.userDetails?.profile_pic, displayUser?.userDetails?.gender)
        showSlider(displayUser)

        if (displayUser.userDetails.work?.jobProfile == null || displayUser.userDetails.work?.jobProfile == "") {
            work_profile.visibility = View.GONE
            iv_work.visibility = View.GONE
        } else {
            work_profile.visibility = View.VISIBLE
            iv_work.visibility = View.VISIBLE
        }
        if (displayUser.userDetails.college?.collegeName == null || displayUser.userDetails.college?.collegeName == "") {
            education.visibility = View.GONE
            iv_education.visibility = View.GONE
        } else {
            education.visibility = View.VISIBLE
            iv_education.visibility = View.VISIBLE
        }

        work_profile.text = displayUser.userDetails.work?.jobProfile
        education.text = displayUser.userDetails.college?.collegeName

        toolbar_profile_partner.title = displayUser.userDetails.name

        location.text = (Utils.calculateDistance(
            displayUser.userDetails.location.coordinates[1],
            displayUser.userDetails.location.coordinates[0],
            user!!.userDetails.location.coordinates[1],
            user!!.userDetails.location.coordinates[0]
        ).toString() + " Kms away")

        profile_description.text = displayUser.userDetails.aboutMe

    }

    @SuppressLint("SetTextI18n")
    private fun showResult(result: JsonObject) {
        if (result["success"].asBoolean) {
            val partner = Gson().fromJson(result, UserResponseModel::class.java)
            AppPreferences.savePartner(partner!!)


        } else if (!result["success"].asBoolean) {

            val duration = Toast.LENGTH_SHORT
            val context = null
            Toast.makeText(context, result["message"].toString(), duration)
                .show()

        }

        //ApiService.authUser = user

    }

    private fun showError(error: String?) {
        Log.e("error", error!!)
        error.showToastLong(this)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (resultCode == Activity.RESULT_OK && requestCode == EDIT_PROFILE_REQUEST) {
            user = AppPreferences.getUser()
            viewUser(user!!)
        }
    }

}
