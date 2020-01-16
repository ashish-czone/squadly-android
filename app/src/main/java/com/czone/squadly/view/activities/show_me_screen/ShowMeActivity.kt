package com.czone.squadly.view.activities.show_me_screen

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.*
import androidx.lifecycle.Observer
import com.czone.squadly.response_models.user_response_model.UserResponseModel
import com.czone.squadly.R
import com.czone.squadly.utils.AppPreferences
import com.czone.squadly.utils.showToastLong
import com.czone.squadly.view.activities.BaseActivity
import kotlinx.android.synthetic.main.activity_show_me_screen.*

class ShowMeActivity : BaseActivity() {

    private var options: ArrayList<LinearLayout> = ArrayList()
    private var searchingFor: Int? = null

    private var user: UserResponseModel? = null
    private var isEdited = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_show_me_screen)
        user = AppPreferences.getUser()
        handlingResponse()

        options.add(sm_option_1)
        options.add(sm_option_2)
        options.add(sm_option_3)
        options.add(sm_option_4)

        if (user != null && user!!.userDetails.isLeader) {
            showme_msg.visibility = View.GONE
            searchingFor = user!!.userDetails.loginReason!!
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
                searchingFor = partner.userDetails.loginReason!!
                options.forEachIndexed { index, linearLayout ->
                    if (index + 1 == searchingFor) {
                        showImage(searchingFor!!)
                        linearLayout.alpha = 0.5F
                    }
                    if (user!!.userDetails.isLeader) {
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
            onBackPressed()
        }

    }

    private fun handlingResponse() {
        baseViewModel?.modelResponse?.observe(this, Observer {response->
            baseViewModel?.hideProgressDialog()
            if(response.success)
                showResult(response.data!! as UserResponseModel)
            else
                showError(response.errorMessage)
        })
    }

    override fun onBackPressed() {

        if(isEdited)
            editProfile()
        else
            super.onBackPressed()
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
        isEdited = true
        showImage(value)
        searchingFor = value
    }


    private fun editProfile() {
        if (!user?.userDetails?.isLeader!!) {
            finish()
            return
        }
//        val nameTxt: EditText = findViewById(R.id.input_name)
        val user = AppPreferences.getUser()
        val editProfileRequest: MutableMap<String, Any?> = mutableMapOf(
            "_id" to user?.userDetails?._id.toString(),
            "login_reason" to searchingFor
        )

        baseViewModel?.showProgressDialog(this)
        baseViewModel?.editProfile(editProfileRequest)
        /*disposable =
            ApiService.instance.editProfile(editProfileRequest)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(
                    { result -> showResult(result) },
                    { error -> showError(error.message) }
                )*/
    }

    private fun showResult(userResponse: UserResponseModel) {
        if (userResponse.success) {
            AppPreferences.saveUser(userResponse)
            Log.d("info", userResponse.toString())
            finish()
        } else if (!userResponse.success) {
            userResponse.message?.showToastLong(this)
            finish()
        }
    }

    private fun showError(error: String?) {
        Log.e("error", error!!)
        error.showToastLong(this)
        finish()
    }

    override fun onDestroy() {
        super.onDestroy()
        baseViewModel?.clearDisposables()
    }

}
