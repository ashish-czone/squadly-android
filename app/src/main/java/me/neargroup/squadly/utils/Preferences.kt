package me.neargroup.squadly.utils

import android.content.SharedPreferences
import android.util.Log
import me.neargroup.squadly.network.ApiCallInterface
import me.neargroup.squadly.response_models.user_response.UserResponseModel
import com.google.gson.Gson
import io.reactivex.SingleObserver

import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.disposables.Disposable
import io.reactivex.schedulers.Schedulers
import javax.inject.Inject


class Preferences @Inject constructor(
    private val sharedPrefs: SharedPreferences,
    private val apiCallInterface: ApiCallInterface
) {


    private val gSon = Gson()

    fun clearSharedPreferences() = sharedPrefs.edit().clear().apply()

    fun saveState(key: String, value: String) {
        val editor = sharedPrefs.edit()
        editor.putString(key, value)
        editor.apply()
    }

    fun getState(key: String): String? {
        return sharedPrefs.getString(key, "")
    }

    /*fun saveStateBoolean(key: String, value: Boolean) {
        val editor = sharedPrefs.edit()
        editor.putBoolean(key, value)
        editor.apply()
    }*/

    /*fun getStateBoolean(key: String): Boolean {
        return sharedPrefs.getBoolean(key, true)
    }*/

    fun savePartner(partner: UserResponseModel) {

        val jsonString = gSon.toJson(partner)
        saveState(AppConstants.PARTNER, jsonString)
    }

    private fun getPartner(): UserResponseModel? {
        val json = getState(AppConstants.PARTNER) ?: return null
        return gSon.fromJson(json, UserResponseModel::class.java)

    }


    fun saveUser(user: UserResponseModel) {
        val storedUser: UserResponseModel? = getUser()
        if (user.authentication == null) {
            user.authentication = storedUser?.authentication
        }

        val jsonString = gSon.toJson(user)
        saveState(AppConstants.USER, jsonString)
    }

    fun getUser(): UserResponseModel? {
        val json = getState(AppConstants.USER) ?: return null
        return gSon.fromJson(json, UserResponseModel::class.java)
    }

    fun onPartnerFetched(callback: (UserResponseModel) -> Unit) {
        val partner = getPartner()
        if (partner == null) {
            val user = getUser()
            val getProfileRequest: MutableMap<String, Any?> = mutableMapOf(
                "_id" to user?.userDetails?.matchUserId
            )
            var disposable: Disposable? = null
            apiCallInterface.getProfile(getProfileRequest)
                .subscribeOn(Schedulers.io())
                .observeOn(AndroidSchedulers.mainThread())
                .subscribe(object : SingleObserver<UserResponseModel> {
                    override fun onSuccess(result: UserResponseModel) {
                        showPartnerResult(result, callback)
                        disposable?.dispose()
                    }

                    override fun onSubscribe(d: Disposable) {
                        disposable = d
                    }

                    override fun onError(e: Throwable) {
                        showPartnerError(e.message)
                    }

                }
                )
        } else {
            callback(partner)
        }
    }

    private fun showPartnerResult(
        partnerResponse: UserResponseModel,
        callback: (UserResponseModel) -> Unit
    ) {
        if (partnerResponse.success) {
            savePartner(partnerResponse)
            callback(partnerResponse)

        } else if (!partnerResponse.success) {
            Log.d("error", partnerResponse.message!!)
        }
    }

    private fun showPartnerError(error: String?) {
        Log.e("error", error!!)
    }


}


