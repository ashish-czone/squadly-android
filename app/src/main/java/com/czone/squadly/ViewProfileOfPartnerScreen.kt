package com.czone.squadly

import android.annotation.SuppressLint
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.content.Intent
import android.util.Log
import android.widget.LinearLayout
import android.widget.Toast
import androidx.core.app.NavUtils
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
import kotlinx.android.synthetic.main.fragment_profile.*
import kotlinx.android.synthetic.main.fragment_profile.profile1_subtext
import kotlinx.android.synthetic.main.fragment_profile.profile1_text

class ViewProfileOfPartnerScreen : AppCompatActivity() {
    var disposable: Disposable? = null
    var user: User? = null
    private lateinit var partner_account: de.hdodenhof.circleimageview.CircleImageView;

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        user = AppState.create().getUser()
        setContentView(R.layout.activity_view_profile_of_partner_screen)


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
            startActivity(Intent(this, EditYourProfileScreen::class.java))
          //  NavUtils.navigateUpFromSameTask(this)


        }
    }

    @SuppressLint("SetTextI18n")
    private fun showResult(result: JsonObject){
        if(result["success"].asBoolean == true){
        user?.partner = Gson().fromJson(result, User::class.java)
        AppState.create().saveUser(user!!)



        Picasso.get().load("http://i.imgur.com/DvpvklR.png").into(profilepic);

            profile1_text.text = user?.partner?.userDetails?.name
            profile1_subtext.text = "${user?.partner?.userDetails?.age}, ${user?.partner?.userDetails?.gender}"
            work_profile.text ="${user?.partner?.userDetails?.work?.job_profile}"
            education.text = "${user?.partner?.userDetails?.college?.college_name}"
            profile1_description1.text = "${user?.partner?.userDetails?.about_me}"
            edit_your_profile_text1.text = user?.partner?.userDetails?.name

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
