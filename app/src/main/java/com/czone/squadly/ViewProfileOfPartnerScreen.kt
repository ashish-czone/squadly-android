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
import com.google.gson.Gson
import com.google.gson.JsonObject
import com.squareup.picasso.Picasso
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.Disposable
import io.reactivex.schedulers.Schedulers
import kotlinx.android.synthetic.main.activity_view_profile_of_partner_screen.*
import kotlinx.android.synthetic.main.activity_view_profile_of_partner_screen.profile1_subtext
import kotlinx.android.synthetic.main.activity_view_profile_of_partner_screen.profile1_text
import kotlinx.android.synthetic.main.activity_view_profile_of_partner_screen.profile2_subtext
import kotlinx.android.synthetic.main.activity_view_profile_of_partner_screen.profile2_text
import kotlinx.android.synthetic.main.fragment_profile.*

class ViewProfileOfPartnerScreen : AppCompatActivity() {
    var disposable: Disposable? = null
    var user: User? = null
    private lateinit var self_account: de.hdodenhof.circleimageview.CircleImageView;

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
            viewUser(user!!, "self")
        }else{
            viewUser(user!!, "partner")
        }

        blockSelf.setOnClickListener {
            viewUser(user!!, "self")
        }
        blockPartner.setOnClickListener {
            viewUser(user!!.partner!!, "partner")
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
//            startActivity(Intent(this, EditYourProfileScreen::class.java))
          //  NavUtils.navigateUpFromSameTask(this)


        }
//        val editBtn: LinearLayout = findViewById(R.id.fab_edit)
//        editBtn.setOnClickListener {
//                       // startActivity(Intent(this, EditYourProfileScreen::class.java))
//            //  NavUtils.navigateUpFromSameTask(this)
//
//
//        }

//        self_account = findViewById(R.id.self_avatar);
//        Picasso.get().load(user?.userDetails?.profile_pic).into(self_account);
//        profile1_text.text = user?.userDetails?.name
//        profile1_subtext.text = "${user?.userDetails?.age}, ${user?.userDetails?.gender}"
//        self_account.setOnClickListener {
//
//        }
    }

    private fun viewUser(user: User, type: String){
        Picasso.get().load("http://i.imgur.com/DvpvklR.png").into(profilepic);
        work_profile.text ="${user?.partner?.userDetails?.work?.job_profile}"
        education.text = "${user?.partner?.userDetails?.college?.college_name}"
        profile1_description1.text = "${user?.partner?.userDetails?.about_me}"
        edit_your_profile_text1.text = user?.partner?.userDetails?.name
        if(type == "self"){
//            self_account = findViewById(R.id.profilepic);
//            Picasso.get().load(user?.userDetails?.profile_pic).into(profilepic);
            work_profile.text ="${user?.userDetails?.work?.job_profile}"
            education.text = "${user?.userDetails?.college?.college_name}"
            profile1_description1.text = "${user?.userDetails?.about_me}"
            edit_your_profile_text1.text = user?.userDetails?.name
        }else{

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
