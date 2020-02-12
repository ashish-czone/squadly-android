package me.neargroup.squadly.views.activities.account_handling_screens

import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.*
import androidx.lifecycle.Observer
import kotlinx.android.synthetic.main.activity_show_me_screen.*
import me.neargroup.squadly.response_models.user_response.UserResponseModel
import me.neargroup.squadly.R
import me.neargroup.squadly.utils.showToastLong
import me.neargroup.squadly.views.activities.BaseActivity

class ShowMeActivity : BaseActivity() {

    private var options: ArrayList<LinearLayout> = ArrayList()
    private var searchingFor: Int? = null

    private var user: UserResponseModel? = null
    private var isEdited = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_show_me_screen)
        user = appPreferences.getUser()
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
            }
        } else if (user != null) {
            showme_msg.visibility = View.GONE
            appPreferences.onPartnerFetched { partner ->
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
        apiViewModel.modelResponse.observe(this, Observer { response->
            apiViewModel.hideProgressDialog()
            if(response.success)
                showResult(response.data!! as UserResponseModel)
            else
                showError(response.errorMessage)
        })
    }

    override fun onBackPressed() {

        if(isEdited)
            editProfile()
        else {
            fireStoreViewModel.firebaseAnalytics("ShowMe_Dismiss")
            super.onBackPressed()
        }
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
        val user = appPreferences.getUser()
        val editProfileRequest: MutableMap<String, Any?> = mutableMapOf(
            "_id" to user?.userDetails?._id.toString(),
            "login_reason" to searchingFor
        )

        apiViewModel.showProgressDialog(this)
        apiViewModel.editProfile(editProfileRequest)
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
            appPreferences.saveUser(userResponse)
            Log.d("info", userResponse.toString())
            fireStoreViewModel.firebaseAnalytics("ShowMe_Success")
            finish()
        } else if (!userResponse.success) {
            userResponse.message?.showToastLong(this)
            fireStoreViewModel.firebaseAnalytics("ShowMe_Failure")
            finish()
        }
    }


    override fun onDestroy() {
        super.onDestroy()
        apiViewModel.clearDisposables()
    }

}
