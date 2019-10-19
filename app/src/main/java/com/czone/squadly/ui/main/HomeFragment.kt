package com.czone.squadly.ui.main

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProviders
import android.content.Intent
import android.graphics.Color
import android.util.Log
import android.widget.Button
import android.widget.LinearLayout
import android.widget.Toast
import com.czone.squadly.EditYourProfileScreen
import com.czone.squadly.Models.Squad
import com.czone.squadly.Models.User
import com.czone.squadly.R
import com.czone.squadly.api.ApiService
import com.czone.squadly.utils.AppState
import com.google.gson.Gson
import com.google.gson.JsonObject
import com.google.gson.reflect.TypeToken
import com.squareup.picasso.Picasso
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.Disposable
import io.reactivex.schedulers.Schedulers
import kotlinx.android.synthetic.main.fragment_home.*
import kotlinx.android.synthetic.main.fragment_home.profile2_subtext
import kotlinx.android.synthetic.main.fragment_home.profile2_text
import kotlinx.android.synthetic.main.fragment_profile.*

/**
 * A placeholder fragment containing a simple view.
 */
class HomeFragment : Fragment() {
    private lateinit var partner_account: de.hdodenhof.circleimageview.CircleImageView;
    private lateinit var self_account: de.hdodenhof.circleimageview.CircleImageView;
    var disposable: Disposable? = null
    var user: User? = null

    var squads: List<Squad> = mutableListOf()

    var currentIndex = 0

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val root = inflater.inflate(R.layout.fragment_home, container, false)

        return root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val blockMale:LinearLayout = view.findViewById(R.id.block_male);
        val blockFemale:LinearLayout = view.findViewById(R.id.block_female);
        val workProfile: TextView = view.findViewById(R.id.work_profile)
        user = AppState.create().getUser()

        likeBtn.setOnClickListener {
            seenSquad()
        }

        unlikeBtn.setOnClickListener {
            uneenSquad()
        }

        blockMale.setOnClickListener {
            val txt1 = blockMale.getChildAt(0 ) as TextView;
            txt1.setTextColor(Color.parseColor("#333333"));
            val txt2 = blockMale.getChildAt(1 ) as TextView;
            txt2.setTextColor(Color.parseColor("#333333"));
            val txt3 = blockFemale.getChildAt(0) as TextView
            txt3.setTextColor(Color.parseColor("#C8CDD2"))
            val txt4 = blockFemale.getChildAt(1) as TextView
            txt4.setTextColor(Color.parseColor("#C8CDD2"))
            workProfile.setText("Product Designer")
        }
        blockFemale.setOnClickListener {
            val txt1 = blockMale.getChildAt(0 ) as TextView;
            txt1.setTextColor(Color.parseColor("#C8CDD2"));
            val txt2 = blockMale.getChildAt(1 ) as TextView;
            txt2.setTextColor(Color.parseColor("#C8CDD2"));
            val txt3 = blockFemale.getChildAt(0) as TextView
            txt3.setTextColor(Color.parseColor("#333333"))
            val txt4 = blockFemale.getChildAt(1) as TextView
            txt4.setTextColor(Color.parseColor("#333333"))
            workProfile.setText("Interior Designer")
        }

        val reportButton:LinearLayout = view.findViewById(R.id.reportButton)
        reportButton.setOnClickListener {
            ReportDialogFragment().show(fragmentManager, "Title")
        }

        getNextSquads()


    }

    private fun showResult(result: JsonObject){
        if(result["success"].asBoolean == true){
            val listType = object : TypeToken<List<Squad>>() { }.type
            squads = Gson().fromJson(result["data"], listType)
            showSquad()
        }else if(result["success"].asBoolean == false){

            val duration = Toast.LENGTH_SHORT
            Toast.makeText(context, result["message"].toString(), duration)
                .show()

        }

        //ApiService.authUser = user

    }


    private fun getNextSquads(){
        val request:MutableMap<String, Any?> = mutableMapOf(

            "_id" to user?.userDetails?._id.toString()
        )
        disposable =
            ApiService.instance.getSquad(request)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(
                    { result -> showResult(result) },
                    { error -> showError(error.message) }
                )
    }

    private fun showSquad(){
        if(currentIndex == 2){
            currentIndex = 0
            getNextSquads()
            return
        }
        currentIndex++
        val squad = squads[currentIndex]
        Picasso.get().load(squad.user2!!.userDetails.profile_pic).into(profile1_pic);

        profile2_text.text = squad.user2.userDetails.name
        profile2_subtext.text = "${squad.user2.userDetails.age}, ${squad.user2.userDetails.gender}"
    }

    private fun showError(error:String?){
        Log.e("error", error)
    }

    private fun seenSquad() {
//        val nameTxt: EditText = findViewById(R.id.input_name)
        val user = AppState.create().getUser();
        val seenSquadRequest:MutableMap<String, Any?> = mutableMapOf(
            "_id" to user?.userDetails?._id.toString(),
            "self_squad_id" to user?.userDetails?.squad_id.toString(),
            "squad_id" to user?.partner?.userDetails?.squad_id.toString(),
            "action" to "LIKE"
        )

        disposable =
            ApiService.instance.seenSquad(seenSquadRequest)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(
                    { result -> seenResult(result) },
                    { error -> seenError(error.message) }
                )
    }
    private fun seenResult(json: JsonObject) {
        if (json["success"].asBoolean == true) {
            val user: User? = Gson().fromJson(json, User::class.java)
            AppState.create().saveUser(user!!)
            Log.d("info", user.toString())

        } else if(json["success"].asBoolean == false){
            Log.d("error", json["message"].toString());
            val duration = Toast.LENGTH_SHORT
            Toast.makeText(context, json["message"].toString(), duration)
                .show()



        }
    }
    private fun seenError(error:String?){
        Log.e("error", error)
    }

    private fun uneenSquad() {
//        val nameTxt: EditText = findViewById(R.id.input_name)
        val user = AppState.create().getUser();
        val unseenSquadRequest:MutableMap<String, Any?> = mutableMapOf(
            "_id" to user?.userDetails?._id.toString(),
            "self_squad_id" to user?.userDetails?.squad_id.toString(),
            "squad_id" to user?.partner?.userDetails?.squad_id.toString(),
            "action" to "PASS"
        )

        disposable =
            ApiService.instance.unseenSquad(unseenSquadRequest)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(
                    { result -> unseenResult(result) },
                    { error -> unseenError(error.message) }
                )
    }

    private fun unseenResult(json: JsonObject) {
        if (json["success"].asBoolean == true) {
            val user: User? = Gson().fromJson(json, User::class.java)
            AppState.create().saveUser(user!!)
            Log.d("info", user.toString())

        } else if(json["success"].asBoolean == false){
            Log.d("error", json["message"].toString());
            val duration = Toast.LENGTH_SHORT
            Toast.makeText(context, json["message"].toString(), duration)
                .show()
        }
    }
    private fun unseenError(error:String?){
        Log.e("error", error)
    }

    override fun onPause() {
        super.onPause()
        disposable?.dispose()
    }

}