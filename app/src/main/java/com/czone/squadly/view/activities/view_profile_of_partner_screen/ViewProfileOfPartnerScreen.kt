package com.czone.squadly.view.activities.view_profile_of_partner_screen

import android.annotation.SuppressLint
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.content.Intent
import android.graphics.Color
import android.util.Log
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.Toast
import androidx.viewpager2.widget.ViewPager2
import com.czone.squadly.utils.AppState
import com.czone.squadly.Models.User
import com.czone.squadly.R
import com.czone.squadly.api.ApiService
import com.czone.squadly.Adapters.SliderAdapter
import com.czone.squadly.view.activities.edit_your_profile.EditYourProfileScreen
import com.czone.squadly.utils.Utils
import com.google.gson.Gson
import com.google.gson.JsonObject
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.Disposable
import io.reactivex.schedulers.Schedulers
import kotlinx.android.synthetic.main.activity_view_profile_of_partner_screen.*
import kotlinx.android.synthetic.main.activity_view_profile_of_partner_screen.education
import kotlinx.android.synthetic.main.activity_view_profile_of_partner_screen.location
import kotlinx.android.synthetic.main.activity_view_profile_of_partner_screen.profile1_subtext
import kotlinx.android.synthetic.main.activity_view_profile_of_partner_screen.profile1_text
import kotlinx.android.synthetic.main.activity_view_profile_of_partner_screen.profile2_subtext
import kotlinx.android.synthetic.main.activity_view_profile_of_partner_screen.profile2_text
import kotlinx.android.synthetic.main.activity_view_profile_of_partner_screen.work_profile

class ViewProfileOfPartnerScreen : AppCompatActivity() {
    var disposable: Disposable? = null
    var user: User? = null
    private lateinit var self_account: de.hdodenhof.circleimageview.CircleImageView;
    private lateinit var partner_account: de.hdodenhof.circleimageview.CircleImageView;

    var selectedUserType: String? = null;

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_view_profile_of_partner_screen)
        val blockSelf:LinearLayout = findViewById(R.id.block_self);
        val blockPartner:LinearLayout = findViewById(R.id.block_partner);
        user = AppState.create().getUser()

//        setContentView(R.layout.activity_view_profile_of_partner_screen)

//        self_account = findViewById(R.id.self_avatar);
//        Picasso.get().load(user?.userDetails?.profile_pic).into(self_account);
//        profile1_text.text = user?.userDetails?.name
//        profile1_subtext.text = "${user?.userDetails?.age}, ${user?.userDetails?.gender}"
//        self_account.setOnClickListener {
//
//        }

        profile1_text.text = user?.userDetails?.name
        profile1_subtext.text = "${user?.userDetails?.age}, ${user?.userDetails?.gender}"


        AppState.create().onPartnerFetched { partner ->
                profile2_text.text = partner?.userDetails?.name
            profile2_subtext.text = "${partner?.userDetails?.age}, ${partner?.userDetails?.gender}"
            if(selectedUserType != "self"){
                viewUser(partner!!)
            }
        }

        selectedUserType = intent.getStringExtra("selectedUserType")
        if(selectedUserType == "self"){
            viewUser(user!!)

        }
        toggleHighlighted(selectedUserType!!)
        blockSelf.setOnClickListener {
            viewUser(user!!)
            toggleHighlighted("self")
        }
        blockPartner.setOnClickListener {
            AppState.create().onPartnerFetched { partner ->
                viewUser(partner)
            }

            toggleHighlighted("partner")
        }


        val request: MutableMap<String, Any?> = mutableMapOf(

            "_id" to user?.userDetails?.match_user_id
        )

        disposable =
            ApiService.instance.getProfile(request)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(
                    { result -> showResult(result) },
                    { error -> showError(error.message) }
                )

        val backBtn: LinearLayout = findViewById(R.id.EditProfileBackBtn)
        backBtn.setOnClickListener {
            finish()
        }


        fab_edit.setOnClickListener {
            startActivity(Intent(this, EditYourProfileScreen::class.java))


        }



//        self_account = findViewById(R.id.self_avatar);
//        Picasso.get().load(user?.userDetails?.profile_pic).into(self_account);
//        profile1_text.text = user?.userDetails?.name
//        profile1_subtext.text = "${user?.userDetails?.age}, ${user?.userDetails?.gender}"
//        self_account.setOnClickListener {
//
//        }
    }

    override fun onResume() {
        super.onResume()
        user = AppState.create().getUser()

        if(selectedUserType == "self"){
            viewUser(user!!)

        }else{
            AppState.create().onPartnerFetched { partner ->
                viewUser(partner!!)
            }

        }
        toggleHighlighted(selectedUserType!!)
    }

    override fun onBackPressed() {
        finish()
    }

    private fun toggleHighlighted(type: String){
        if(type == "self"){
            profile1_text.setTextColor(Color.parseColor("#333333"))
            profile1_subtext.setTextColor(Color.parseColor("#333333"))
            profile2_text.setTextColor(Color.parseColor("#C8CDD2"))
            profile2_subtext.setTextColor(Color.parseColor("#C8CDD2"))
            fab_edit.show()
        }else{
            profile1_text.setTextColor(Color.parseColor("#C8CDD2"))
            profile1_subtext.setTextColor(Color.parseColor("#C8CDD2"))
            profile2_text.setTextColor(Color.parseColor("#333333"))
            profile2_subtext.setTextColor(Color.parseColor("#333333"))
            fab_edit.hide()
        }
    }



    private fun showSlider(user: User){
        if(user.userDetails.images.count() > 1){

            for (i in 0 until profilepic_indicator.childCount){
                if( i < user.userDetails.images.count()){
                    profilepic_indicator.getChildAt(i).visibility = View.VISIBLE
                }else{
                    profilepic_indicator.getChildAt(i).visibility = View.GONE
                }

            }
            var lastImage = (profilepic_indicator.getChildAt(user.userDetails.images.count() - 1) as ImageView)
            var lp = lastImage.layoutParams as ViewGroup.MarginLayoutParams
            lp.setMargins(0, 0, 0, 0);
            lastImage.layoutParams = lp
            lastImage.requestLayout()
            profilepic_indicator.visibility = View.VISIBLE
        }else{
            profilepic_indicator.visibility = View.GONE
        }
        var adapter2: SliderAdapter =
            SliderAdapter(
                applicationContext,
                user.userDetails.images,
                null,
                user.userDetails.gender!!
            );
        profilepic.adapter = adapter2

        profilepic.registerOnPageChangeCallback(object: ViewPager2.OnPageChangeCallback() {
            //override method(s) what you need it
            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)
                for (i in 0 until user.userDetails.images.count()){
                    if( i == position ){
                        (profilepic_indicator.getChildAt(i) as ImageView).setImageResource(R.drawable.white_dot)
                    }else{
                        (profilepic_indicator.getChildAt(i) as ImageView).setImageResource(R.drawable.white_dot_25)
                    }

                }
            }

        })
    }


    private fun viewUser(displayUser: User){
//        Picasso.get().load(displayUser?.userDetails?.profile_pic).into(profilepic);
        //Utils.showProfilePic(profilepic, displayUser?.userDetails?.profile_pic, displayUser?.userDetails?.gender)
        showSlider(displayUser!!)

        if(displayUser?.userDetails?.work?.job_profile == null || displayUser?.userDetails?.work?.job_profile == ""){
            work_profile_wrapper.visibility = View.GONE
        }else{
            work_profile_wrapper.visibility = View.VISIBLE
        }
        if(displayUser?.userDetails?.college?.college_name == null || displayUser?.userDetails?.college?.college_name == ""){
            education_wrapper.visibility = View.GONE
        }else{
            education_wrapper.visibility = View.VISIBLE
        }

        work_profile.text ="${displayUser?.userDetails?.work?.job_profile}"
        education.text = "${displayUser?.userDetails?.college?.college_name}"

        edit_your_profile_text1.text = displayUser?.userDetails?.name

        if(displayUser.userDetails.location1 != null && user!!.userDetails.location1 != null){
            location.text = Utils.calculateDistance(
                displayUser.userDetails.location1.coordinates[1],
                displayUser.userDetails.location1.coordinates[0],
                user!!.userDetails.location1.coordinates[1],
                user!!.userDetails.location1.coordinates[0]
            ).toString() + " Kms away"
        }else{
            location.text = "0 Kms away"
        }


        if(displayUser?.userDetails?.about_me == null){
            profile1_description1.text = ""
        }else{
            profile1_description1.text = "${displayUser?.userDetails?.about_me}"
        }

    }

    @SuppressLint("SetTextI18n")
    private fun showResult(result: JsonObject){
        if(result["success"].asBoolean == true){
        val partner = Gson().fromJson(result, User::class.java)
        AppState.create().savePartner(partner!!)





        }else if(result["success"].asBoolean == false){

            val duration = Toast.LENGTH_SHORT
                val context = null
                Toast.makeText(context, result["message"].toString(), duration)
                .show()

        }

        //ApiService.authUser = user

    }

    private fun showError(error:String?){
        Log.e("error", error)
    }

}
