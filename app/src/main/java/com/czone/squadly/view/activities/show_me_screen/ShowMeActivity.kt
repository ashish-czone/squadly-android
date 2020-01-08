package com.czone.squadly.view.activities.show_me_screen

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.*
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProviders
import com.czone.squadly.models.User
import com.czone.squadly.R
import com.czone.squadly.utils.AppPreferences
import com.czone.squadly.utils.showToastLong
import com.czone.squadly.view_model.BaseViewModel
import com.google.gson.Gson
import com.google.gson.JsonObject
import kotlinx.android.synthetic.main.activity_edit_your_profile_screen.progressBar_cyclic
import kotlinx.android.synthetic.main.activity_show_me_screen.*

class ShowMeActivity : AppCompatActivity() {

    private var options: ArrayList<LinearLayout> = ArrayList()
    private var searchingFor: Int? = null

    private var user: User? = null
    private lateinit var baseViewModel: BaseViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_show_me_screen)
        baseViewModel = ViewModelProviders.of(this).get(BaseViewModel::class.java)
        user = AppPreferences.getUser()
        handlingResponse()

        options.add(sm_option_1)
        options.add(sm_option_2)
        options.add(sm_option_3)
        options.add(sm_option_4)

        if (user != null && user!!.userDetails.is_leader) {
            showme_msg.visibility = View.GONE
            searchingFor = user!!.userDetails.login_reason!!
            options.forEachIndexed { index, linearLayout ->
                if (index + 1 == searchingFor) {
                    showImage(searchingFor!!)

                }
                linearLayout.setOnClickListener {
                    onOptionClicked(index + 1)
                }
//                if (user!!.userDetails.is_leader) {

//                    }
            }
        } else if (user != null) {
            showme_msg.visibility = View.GONE
            AppPreferences.onPartnerFetched { partner ->
                searchingFor = partner.userDetails.login_reason!!
                options.forEachIndexed { index, linearLayout ->
                    if (index + 1 == searchingFor) {
                        showImage(searchingFor!!)
                        linearLayout.alpha = 0.5F
                    }
                    if (user!!.userDetails.is_leader) {
                        linearLayout.setOnClickListener {
                            onOptionClicked(index + 1)
                        }
                    }

                }
            }

        }

        /*if (!user!!.userDetails.is_leader) {
            options.forEachIndexed { _, linearLayout ->
                linearLayout.alpha = 0.5F
            }
            showme_msg.visibility = View.VISIBLE
        } else {
            showme_msg.visibility = View.GONE
        }*/

        toolbar_show_me.setNavigationOnClickListener {

            editProfile()

        }

    }

    private fun handlingResponse() {
        baseViewModel.getResponse().observe(this, Observer {response->
            baseViewModel.hideProgressDialog()
            if(response.success)
                showResult(response.data!!)
            else
                showError(response.errorMessage)
        })
    }

    override fun onBackPressed() {
        progressBar_cyclic.visibility = View.VISIBLE
        editProfile()
    }

    private fun hideViews() {
        sm_option_1_img.visibility = View.INVISIBLE
        sm_option_2_img.visibility = View.INVISIBLE
        sm_option_3_img.visibility = View.INVISIBLE
        sm_option_4_img.visibility = View.INVISIBLE
    }

    private fun showImage(index: Int) {
        hideViews()
        when (index) {
            1 -> {
                sm_option_1_img.visibility = View.VISIBLE
            }
            2 -> {
                sm_option_2_img.visibility = View.VISIBLE
            }
            3 -> {
                sm_option_3_img.visibility = View.VISIBLE
            }
            4 -> {
                sm_option_4_img.visibility = View.VISIBLE
            }
        }

    }

    private fun onOptionClicked(value: Int) {
        showImage(value)
        searchingFor = value
    }


    private fun editProfile() {
        if (!user?.userDetails?.is_leader!!) {
            finish()
            return
        }
//        val nameTxt: EditText = findViewById(R.id.input_name)
        val user = AppPreferences.getUser()
        val editProfileRequest: MutableMap<String, Any?> = mutableMapOf(
            "_id" to user?.userDetails?._id.toString(),
            "login_reason" to searchingFor
        )

        baseViewModel.showProgressDialog(this)
        baseViewModel.editProfile(editProfileRequest)
        /*disposable =
            ApiService.instance.editProfile(editProfileRequest)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(
                    { result -> showResult(result) },
                    { error -> showError(error.message) }
                )*/
    }

    private fun showResult(json: JsonObject) {
        progressBar_cyclic.visibility = View.GONE
        if (json["success"].asBoolean) {
            val user: User? = Gson().fromJson(json, User::class.java)
            AppPreferences.saveUser(user!!)
            Log.d("info", user.toString())
            finish()
        } else if (!json["success"].asBoolean) {
            Log.d("error", json["message"].toString())
            json["message"].toString().showToastLong(this)
            finish()
        }
    }

    private fun showError(error: String?) {
        Log.e("error", error)
        error?.showToastLong(this)
        finish()
    }

    override fun onPause() {
        super.onPause()
        baseViewModel.clearDisposables()
    }
}
