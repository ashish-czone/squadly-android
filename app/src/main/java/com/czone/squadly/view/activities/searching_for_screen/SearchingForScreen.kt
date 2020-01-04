package com.czone.squadly.view.activities.searching_for_screen

import android.content.Intent
import android.graphics.Color
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.View
import android.widget.*
import com.czone.squadly.R
import com.czone.squadly.utils.AppPreferences
import com.czone.squadly.view.activities.select_age_screen.SelectAgeScreen
import kotlinx.android.synthetic.main.activity_searching_for_screen.*

class SearchingForScreen : AppCompatActivity() {


    private var options: ArrayList<LinearLayout> = ArrayList()

//    var disposable: Disposable? = null

    private var searchingFor: Int? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_searching_for_screen)

        val user = AppPreferences.getUser()
//        if(user != null){
//            searchingFor = user.userDetails.login_reason!!
//        }
        searching_for_submit.setOnClickListener {
            user!!.userDetails.login_reason = searchingFor
            AppPreferences.saveUser(user)
            startActivity(Intent(this, SelectAgeScreen::class.java))
        }

        option_date.setOnClickListener {
            onOptionClicked(it, 1)
        }

        options.add(option_date)

        option_platonic.setOnClickListener {
            onOptionClicked(it, 2)
        }

        options.add(option_platonic)

        option_couple_friends.setOnClickListener {
            onOptionClicked(it, 3)
        }

        options.add(option_couple_friends)

        option_couple_kids.setOnClickListener {
            onOptionClicked(it, 4)
        }

        options.add(option_couple_kids)

        options.forEachIndexed { index, linearLayout ->
            if (index + 1 == searchingFor) {
                onOptionClicked(linearLayout, index)
            }
        }

    }

    private fun onOptionClicked(view: View, value: Int) {
        options.forEach {
            it.isSelected = false
            val txt1: TextView = it.getChildAt(0) as TextView
            txt1.setTextColor(Color.parseColor("#000000"))
            val txt2: TextView = it.getChildAt(1) as TextView
            txt2.setTextColor(Color.parseColor("#000000"))
            searchingFor = value
        }
        searching_for_submit.isEnabled = true
        view.isSelected = true
        val lay: LinearLayout = view as LinearLayout
        val txt1: TextView = lay.getChildAt(0) as TextView
        txt1.setTextColor(Color.parseColor("#FFFFFF"))
        val txt2: TextView = lay.getChildAt(1) as TextView
        txt2.setTextColor(Color.parseColor("#FFFFFF"))
    }

//    private fun editProfile() {
//
//        val editProfileRequest:MutableMap<String, Any> = mutableMapOf(
//
//            "_id" to ApiService.authUser.userDetails._id,
//            "login_reason" to searchingFor
//        )
//
//        disposable =
//            ApiService.instance.onboarding(editProfileRequest)
//                .subscribeOn(Schedulers.io())
//                .observeOn(AndroidSchedulers.mainThread())
//                .subscribe(
//                    { result -> showResult(result) },
//                    { error -> showError(error.message) }
//                )
//    }
//
//    private fun showResult(result: JSONObject){
//        if(result["success"] == true){
//            startActivity(Intent(this, TurnOnLocationScreen::class.java))
//        }else if(result["success"] == false){
//            //Log.d("error", result['message'])
//            val text = "Hello toast!"
//            val duration = Toast.LENGTH_SHORT
//            Toast.makeText(applicationContext, text, duration).also(block = Toast::show)
//
//        }
//
//        //ApiService.authUser = user
//
//    }
//
//    private fun showError(error:String?){
//        Log.e("error", error)
//    }
//
//    override fun onPause() {
//        super.onPause()
//        disposable?.dispose()
//    }
}
