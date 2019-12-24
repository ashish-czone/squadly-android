package com.czone.squadly.view.fragments.profile_fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import android.content.Intent
import android.util.Log
import android.widget.LinearLayout
import android.widget.Toast
import com.czone.squadly.*
import com.czone.squadly.Models.User
import com.czone.squadly.api.ApiService
import com.czone.squadly.view.activities.edit_your_profile.EditYourProfileScreen
import com.czone.squadly.view.activities.help_centre.HelpCentreScreen
import com.czone.squadly.view.activities.preferences_screen.PreferencesScreen
import com.czone.squadly.view.activities.settings_screen.SettingsScreen
import com.czone.squadly.view.activities.view_profile_of_partner_screen.ViewProfileOfPartnerScreen
import com.czone.squadly.utils.AppState
import com.czone.squadly.utils.Utils
import com.google.gson.Gson
import com.google.gson.JsonObject
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.Disposable
import io.reactivex.schedulers.Schedulers
import kotlinx.android.synthetic.main.fragment_profile.profile1_subtext
import kotlinx.android.synthetic.main.fragment_profile.profile1_text
import kotlinx.android.synthetic.main.fragment_profile.profile2_subtext
import kotlinx.android.synthetic.main.fragment_profile.profile2_text


/**
 * A placeholder fragment containing a simple view.
 */
class ProfileFragment : Fragment() {

    private lateinit var edit_your_profile: LinearLayout;
    private lateinit var preferences: LinearLayout;
    private lateinit var settings: LinearLayout;
    private lateinit var blockself: LinearLayout;
    private lateinit var blockpartner: LinearLayout;
    private lateinit var help_centre: LinearLayout;
    private lateinit var partner_account: de.hdodenhof.circleimageview.CircleImageView;
    private lateinit var self_account: de.hdodenhof.circleimageview.CircleImageView;
//    val blockself:LinearLayout = findViewById(R.id.block_male);
//    val blockpartner:LinearLayout = findViewById(R.id.linearLayout);

    var disposable: Disposable? = null
    var user: User? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val root = inflater.inflate(R.layout.fragment_profile, container, false)

        return root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        getPartner()
        user = AppState.create().getUser()

        updatePartnerUI();

        edit_your_profile = view.findViewById(R.id.edit_your_profile);
        edit_your_profile.setOnClickListener {
            startActivity(Intent(activity, EditYourProfileScreen::class.java));
        }

        preferences = view.findViewById(R.id.preferences);
        preferences.setOnClickListener {
            startActivity(Intent(activity, PreferencesScreen::class.java));
        }

        settings = view.findViewById(R.id.settings);
        settings.setOnClickListener {
            startActivity(Intent(activity, SettingsScreen::class.java));
        }

        help_centre = view.findViewById(R.id.help_centre);
        help_centre.setOnClickListener {
            startActivity(Intent(activity, HelpCentreScreen::class.java));
        }





        self_account = view.findViewById(R.id.self_avatar);
//        Picasso.get().load(user?.userDetails?.profile_pic).into(self_account);
        Utils.showProfilePic(self_account, "profile_"+user?.userDetails?._id, user?.userDetails?.gender)
        profile1_text.text = user?.userDetails?.name
        profile1_subtext.text = "${user?.userDetails?.age}, ${user?.userDetails?.gender}"
        self_account.setOnClickListener {
            var intent = Intent(activity, ViewProfileOfPartnerScreen::class.java)
            intent.putExtra("selectedUserType", "self")
            startActivity(intent);
        }
        blockself = view.findViewById(R.id.block_male);
        blockself.setOnClickListener {
            var intent = Intent(activity, ViewProfileOfPartnerScreen::class.java)
            intent.putExtra("selectedUserType", "self")
            startActivity(intent);

        }

        val request:MutableMap<String, Any?> = mutableMapOf(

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
    }

    override fun onDestroy() {
        this.disposable?.dispose()
        super.onDestroy()
    }

    private fun updatePartnerUI(){
        if(view == null){
            return
        }
        partner_account = view!!.findViewById(R.id.partner_avatar);
        //Picasso.get().load(partner?.userDetails?.profile_pic).into(partner_account);
        val partner = AppState.create().getPartner()
        Utils.showProfilePic(partner_account, "profile_"+partner?.userDetails?._id, partner?.userDetails?.gender)
        profile2_text.text = partner?.userDetails?.name
        profile2_subtext.text = "${partner?.userDetails?.age}, ${partner?.userDetails?.gender}"
        partner_account.setOnClickListener {
            var intent = Intent(activity, ViewProfileOfPartnerScreen::class.java)
            intent.putExtra("selectedUserType", "partner")
            startActivity(intent);
        }
        blockpartner = view!!.findViewById(R.id.linearLayout);
        blockpartner.setOnClickListener {
            var intent = Intent(activity, ViewProfileOfPartnerScreen::class.java)
            intent.putExtra("selectedUserType", "partner")
            startActivity(intent);

        }
    }

    private fun getPartner() {
//        val nameTxt: EditText = findViewById(R.id.input_name)
        user = AppState.create().getUser();
        val getProfileRequest:MutableMap<String, Any?> = mutableMapOf(
            "_id" to user?.userDetails?.match_user_id
        )

        disposable =
            ApiService.instance.getProfile(getProfileRequest)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(
                    { result -> showPartnerResult(result) },
                    { error -> showPartnerError(error.message) }
                )
    }

    private fun showPartnerResult(json: JsonObject) {
        if (json["success"].asBoolean == true) {
//            val user: User? = Gson().fromJson(json, User::class.java)
//            AppState.create().saveUser(user!!)
            val partner = Gson().fromJson(json, User::class.java)
            AppState.create().savePartner(partner!!)
            updatePartnerUI();
            Log.d("info", user.toString())

        } else if(json["success"].asBoolean == false){
            Log.d("error", json["message"].toString());

        }
    }
    private fun showPartnerError(error:String?){
        Log.e("error", error)
    }

    override fun onResume() {
        super.onResume()
        user = AppState.create().getUser()
        Utils.showProfilePic(self_account, "profile_"+user?.userDetails?._id, user?.userDetails?.gender)
    }
    private fun showResult(result: JsonObject){
        if(result["success"].asBoolean == true){
            val partner = Gson().fromJson(result, User::class.java)
            AppState.create().savePartner(partner!!)



//            Picasso.get().load("http://i.imgur.com/DvpvklR.png").into(partner_account);


        }else if(result["success"].asBoolean == false){

            val duration = Toast.LENGTH_SHORT
            Toast.makeText(context, result["message"].toString(), duration)
                .show()

        }

        //ApiService.authUser = user

    }

    private fun showError(error:String?){
        Log.e("error", error)
    }

}