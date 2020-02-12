package me.neargroup.squadly.views.activities.login_steps_screens

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.*
import kotlinx.android.synthetic.main.activity_searching_for_screen.*
import me.neargroup.squadly.R
import me.neargroup.squadly.views.activities.BaseActivity

class SearchingForActivity : BaseActivity() {


    private var options: ArrayList<LinearLayout> = ArrayList()

//    var disposable: Disposable? = null

    private var searchingFor: Int? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_searching_for_screen)

        val user = appPreferences.getUser()

        searching_for_submit.setOnClickListener {
            user!!.userDetails.loginReason = searchingFor
            when(searchingFor){
                1 -> fireStoreViewModel.firebaseAnalytics("Selected_Double_Date")
                2->fireStoreViewModel.firebaseAnalytics("Selected_Platonic_Friends")
                3->fireStoreViewModel.firebaseAnalytics("Selected_Couple_Friends")
                4->fireStoreViewModel.firebaseAnalytics("Selected_Couple_Friends_With_Kids")
            }
            appPreferences.saveUser(user)
            startActivity(Intent(this, SelectAgeActivity::class.java))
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

}
