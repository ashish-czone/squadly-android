package com.czone.squadly

import android.content.Intent
import android.graphics.Color
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.*
import com.czone.squadly.Models.User
import com.czone.squadly.api.ApiService
import com.czone.squadly.utils.AppState
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.Disposable
import io.reactivex.schedulers.Schedulers
import org.json.JSONObject
import org.w3c.dom.Text

class SearchingForScreen : AppCompatActivity() {

    private lateinit var searchingForBtn: Button;

    private var options: ArrayList<LinearLayout> = ArrayList();

//    var disposable: Disposable? = null

    var searchingFor:Int = 1;

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_searching_for_screen)

        val login_reason = AppState.create(applicationContext).getState("login_reason");
        if(login_reason != ""){
            searchingFor = login_reason.toInt();
        }



        searchingForBtn = findViewById<Button>(R.id.searching_for_submit);
        searchingForBtn.setOnClickListener {
            AppState.create(applicationContext).saveState("login_reason", searchingFor.toString());
            startActivity(Intent(this, TurnOnLocationScreen::class.java));
        }

        val option1:LinearLayout = findViewById(R.id.option_date)
        option1.setOnClickListener {
            onOptionClicked(it, 1)
        }

        options.add(option1)

        val option2:LinearLayout = findViewById(R.id.option_platonic)
        option2.setOnClickListener {
            onOptionClicked(it, 2)
        }

        options.add(option2)

        val option3:LinearLayout = findViewById(R.id.option_couple_friends)
        option3.setOnClickListener {
            onOptionClicked(it, 3)
        }

        options.add(option3)

        val option4:LinearLayout = findViewById(R.id.option_couple_kids)
        option4.setOnClickListener {
            onOptionClicked(it, 4)
        }

        options.add(option4)

        options.forEachIndexed { index, linearLayout ->
            if (index+1 == searchingFor){
                onOptionClicked(linearLayout, index)
            }
        }

    }

    fun onOptionClicked(view: View, value: Int){
        options.forEach {
            it.isSelected = false
            var txt1: TextView = it.getChildAt(0) as TextView;
            txt1.setTextColor(Color.parseColor("#000000"))
            var txt2: TextView = it.getChildAt(1) as TextView;
            txt2.setTextColor(Color.parseColor("#000000"))

            searchingFor = value
        }
        searchingForBtn.isEnabled = true
        view.isSelected = true
        var lay:LinearLayout = view as LinearLayout;
        var txt1: TextView = lay.getChildAt(0) as TextView;
        txt1.setTextColor(Color.parseColor("#FFFFFF"))
        var txt2: TextView = lay.getChildAt(1) as TextView;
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
//            startActivity(Intent(this, TurnOnLocationScreen::class.java));
//        }else if(result["success"] == false){
//            //Log.d("error", result['message']);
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
