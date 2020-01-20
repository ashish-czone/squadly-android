package com.czone.squadly.views.activities

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Observer
import androidx.lifecycle.ViewModelProviders
import com.czone.squadly.response_models.user_response.GetUpdatedDetailsResponse
import com.czone.squadly.response_models.user_response.UserResponseModel
import com.czone.squadly.utils.AppPreferences
import com.czone.squadly.utils.Utils
import com.czone.squadly.utils.showToastLong
import com.czone.squadly.views.activities.starting_screens.HomeActivity
import com.czone.squadly.views.activities.pair_un_pair_screens.UnPairedActivity
import com.czone.squadly.view_model.BaseViewModel
import com.czone.squadly.view_model.DatabaseViewModel
import com.czone.squadly.view_model.FirestoreViewModel

abstract class BaseActivity: AppCompatActivity() {


    var baseViewModel:BaseViewModel?=null
    var fireStoreViewModel:FirestoreViewModel?=null
    var databaseViewModel:DatabaseViewModel?=null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        baseViewModel = ViewModelProviders.of(this).get(BaseViewModel::class.java)
        fireStoreViewModel = ViewModelProviders.of(this).get(FirestoreViewModel::class.java)
        databaseViewModel = ViewModelProviders.of(this).get(DatabaseViewModel::class.java)
    }

    fun getUserDetailsFromBase(){
        val user = AppPreferences.getUser()
        if(user?.userDetails?._id!=null){
            handlingUserResponse()
            val requestId: MutableMap<String, Any?> = mutableMapOf(
                "_id" to user.userDetails._id
            )
            baseViewModel?.getUpdatedDetails(requestId)
        }
    }

    private fun handlingUserResponse(){
        baseViewModel?.modelResponse?.observe(this, Observer {response->
            if(response.success ) {
                val updatedDetailsResponse = (response.data as GetUpdatedDetailsResponse)
                if(updatedDetailsResponse.success){
                    //Decode result to user and save in state
                    val userResponse = UserResponseModel(
                        success = true,
                        message = "user_details",
                        userDetails = updatedDetailsResponse.userDetails,
                        authentication = updatedDetailsResponse.authentication,
                        is_invite_code_linked = updatedDetailsResponse.is_invite_code_linked,
                        isNewUser = updatedDetailsResponse.isNewUser)
                    AppPreferences.saveUser(userResponse)
                    if(updatedDetailsResponse.partnerUserDetails!=null){
                        val partnerResponse =  UserResponseModel(
                            success = true,
                            message = "partner_details",
                            userDetails = updatedDetailsResponse.partnerUserDetails!!)
                        AppPreferences.savePartner(partnerResponse)
                    }
                    if(!isFinishing) {
                        Utils.redirectAfterLogin(userResponse, this)
                        finish()
                    }
                }

            }
        })
    }


    fun handlingFireStoreUpdate(activity:BaseActivity){

        fireStoreViewModel?.isSquad?.observe(this, Observer {isSquad->
            if(!isSquad && activity is HomeActivity){
                // if not leader
                if(!AppPreferences.getUser()?.userDetails?.isLeader!!){
                    // redirect to broke or login page let's see
                    AppPreferences.clearSharedPreferences()
                    val intent = Intent(activity,
                        UnPairedActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TASK or Intent.FLAG_ACTIVITY_NEW_TASK
                    startActivity(intent)
                    finish()
                }
            }else if(isSquad && activity !is HomeActivity){
                // if leader
                if(AppPreferences.getUser()?.userDetails?.isLeader!!){
                    // get updated user details and move on to home activity
                    getUserDetailsFromBase()
                }
            }

        })
    }

    fun showError(error:String?){
        Log.e("error", error!!)
        error.showToastLong(this)
    }

}