package com.czone.squadly

import android.annotation.SuppressLint
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.content.Intent
import android.graphics.Color
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.core.app.NavUtils
import androidx.fragment.app.Fragment
import com.czone.squadly.utils.AppState
import com.czone.squadly.*
import com.czone.squadly.Models.User
import com.czone.squadly.api.ApiService
import com.czone.squadly.utils.Utils
import com.google.gson.Gson
import com.google.gson.JsonObject
import com.squareup.picasso.Picasso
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
import kotlinx.android.synthetic.main.fragment_home.*
import kotlinx.android.synthetic.main.fragment_profile.*

class ViewProfileOfPartnerScreen : AppCompatActivity() {
    var disposable: Disposable? = null
    var user: User? = null
    private lateinit var self_account: de.hdodenhof.circleimageview.CircleImageView;
    private lateinit var partner_account: de.hdodenhof.circleimageview.CircleImageView;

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
        profile2_text.text = user?.partner?.userDetails?.name
        profile2_subtext.text = "${user?.partner?.userDetails?.age}, ${user?.partner?.userDetails?.gender}"

        var selectedUserType = intent.getStringExtra("selectedUserType")
        if(selectedUserType == "self"){
            viewUser(user!!)

        }else{
            viewUser(user!!.partner!!)
        }
        toggleHighlighted(selectedUserType)
        blockSelf.setOnClickListener {
            viewUser(user!!)
            Utils.showProfilePic(profilepic, user?.userDetails?.profile_pic, user?.userDetails?.gender)
            toggleHighlighted("self")
        }
        blockPartner.setOnClickListener {
            viewUser(user!!.partner!!)
            Utils.showProfilePic(profilepic, user?.partner?.userDetails?.profile_pic, user?.partner?.userDetails?.gender)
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



    private fun viewUser(displayUser: User){
//        Picasso.get().load(displayUser?.userDetails?.profile_pic).into(profilepic);
        Utils.showProfilePic(profilepic, displayUser?.userDetails?.profile_pic, displayUser?.userDetails?.gender)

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
        location.text = Utils.calculateDistance(
            displayUser.userDetails.location1.coordinates[1],
            displayUser.userDetails.location1.coordinates[0],
            user!!.userDetails.location1.coordinates[1],
            user!!.userDetails.location1.coordinates[0]
        ).toString() + " Kms away"

        if(displayUser?.userDetails?.about_me == null){
            profile1_description1.text = ""
        }else{
            profile1_description1.text = "${displayUser?.userDetails?.about_me}"
        }

    }

    @SuppressLint("SetTextI18n")
    private fun showResult(result: JsonObject){
        if(result["success"].asBoolean == true){
        user?.partner = Gson().fromJson(result, User::class.java)
        AppState.create().saveUser(user!!)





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
