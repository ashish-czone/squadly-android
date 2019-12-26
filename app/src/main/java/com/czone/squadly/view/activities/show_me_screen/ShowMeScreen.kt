package com.czone.squadly.view.activities.show_me_screen

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.*
import com.czone.squadly.Models.User
import com.czone.squadly.R
import com.czone.squadly.api.ApiService
import com.czone.squadly.utils.AppState
import com.google.gson.Gson
import com.google.gson.JsonObject
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.Disposable
import io.reactivex.schedulers.Schedulers
import kotlinx.android.synthetic.main.activity_edit_your_profile_screen.progressBar_cyclic
import kotlinx.android.synthetic.main.activity_show_me_screen.*

class ShowMeScreen : AppCompatActivity() {
    private lateinit var searchingForBtn: LinearLayout;

    private var options: ArrayList<LinearLayout> = ArrayList();
    var searchingFor:Int? = null
    var disposable: Disposable? = null

    var user: User? = null
    var images: MutableList<String> = mutableListOf()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_show_me_screen)
        user = AppState.create().getUser();


        val option1:LinearLayout = findViewById(R.id.show_me_option_1)

        val option2:LinearLayout = findViewById(R.id.show_me_option_2)

        val option3:LinearLayout = findViewById(R.id.show_me_option_3)

        val option4:LinearLayout = findViewById(R.id.show_me_option_4)

        options.add(option1)
        options.add(option2)
        options.add(option3)
        options.add(option4)

        if(user != null && user!!.userDetails.is_leader){
            searchingFor = user!!.userDetails.login_reason!!;
            options.forEachIndexed { index, linearLayout ->
                if (index+1 == searchingFor){
                    showImage(searchingFor!!)
                }
                if(user!!.userDetails.is_leader){
                    linearLayout.setOnClickListener {
                        onOptionClicked(it, index+1)
                    }
                }

            }
        }else{
            ApiService.instance.onPartnerFetched { partner ->
                searchingFor = partner?.userDetails?.login_reason!!;
                options.forEachIndexed { index, linearLayout ->
                    if (index+1 == searchingFor){
                        showImage(searchingFor!!)
                    }
                    if(user!!.userDetails.is_leader){
                        linearLayout.setOnClickListener {
                            onOptionClicked(it, index+1)
                        }
                    }

                }
            }

        }



        if(!user!!.userDetails.is_leader){
            options.forEachIndexed { index, linearLayout ->
                linearLayout.alpha = 0.5F
            }
            showme_msg.visibility = View.VISIBLE
        }
        else{
            showme_msg.visibility = View.GONE
        }
        searchingForBtn = findViewById<LinearLayout>(R.id.searching_submit);
        searchingForBtn.setOnClickListener {
            progressBar_cyclic.visibility = View.VISIBLE
            editProfile()

        }

    }
    override fun onBackPressed() {
        progressBar_cyclic.visibility = View.VISIBLE
        editProfile()
    }

    fun hideViews(){
        val img1:ImageView = findViewById(R.id.show_me_option_1_img)
        img1.visibility = View.INVISIBLE
        val img2:ImageView = findViewById(R.id.show_me_option_2_img)
        img2.visibility = View.INVISIBLE
        val img3:ImageView = findViewById(R.id.show_me_option_3_img)
        img3.visibility = View.INVISIBLE
        val img4:ImageView = findViewById(R.id.show_me_option_4_img)
        img4.visibility = View.INVISIBLE
    }

    fun showImage(index: Int){
        hideViews()
        when(index){
            1 -> {
                val img1:ImageView = findViewById(R.id.show_me_option_1_img)
                img1.visibility = View.VISIBLE
            }
            2 -> {
                val img1:ImageView = findViewById(R.id.show_me_option_2_img)
                img1.visibility = View.VISIBLE
            }
            3 -> {
                val img1:ImageView = findViewById(R.id.show_me_option_3_img)
                img1.visibility = View.VISIBLE
            }
            4 -> {
                val img1:ImageView = findViewById(R.id.show_me_option_4_img)
                img1.visibility = View.VISIBLE
            }
        }

    }

    fun onOptionClicked(view: View, value: Int){
        showImage(value)
        searchingFor = value
    }


    private fun editProfile() {
        if(!user?.userDetails?.is_leader!!){
            finish()
            return
        }
//        val nameTxt: EditText = findViewById(R.id.input_name)
        val user = AppState.create().getUser();
        val editProfileRequest:MutableMap<String, Any?> = mutableMapOf(
            "_id" to user?.userDetails?._id.toString(),
            "login_reason" to searchingFor
        )

        disposable =
            ApiService.instance.editProfile(editProfileRequest)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(
                    { result -> showResult(result) },
                    { error -> showError(error.message) }
                )
    }
    private fun showResult(json: JsonObject) {
        progressBar_cyclic.visibility = View.GONE
        if (json["success"].asBoolean == true) {
            val user: User? = Gson().fromJson(json, User::class.java)
            AppState.create().saveUser(user!!)
            Log.d("info", user.toString())
            finish()
        } else if(json["success"].asBoolean == false){
            Log.d("error", json["message"].toString());


        }
    }

    private fun showError(error:String?){
        Log.e("error", error)
    }

    override fun onPause() {
        super.onPause()
        disposable?.dispose()
    }
}
