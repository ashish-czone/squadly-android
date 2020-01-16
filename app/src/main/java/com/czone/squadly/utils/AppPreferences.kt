package com.czone.squadly.utils

import android.content.Context.MODE_PRIVATE
import android.util.Log
import com.czone.squadly.MainApplication
import com.czone.squadly.response_models.user_response_model.UserResponseModel
import com.czone.squadly.api.ApiService
import com.czone.squadly.utils.AppConstants.sharedPrefName
import com.google.gson.Gson
import com.google.gson.JsonObject
import com.google.gson.reflect.TypeToken
import io.reactivex.android.schedulers.AndroidSchedulers
import io.reactivex.schedulers.Schedulers


object AppPreferences {

    var gson = Gson()

    private val sharedPrefs =
        MainApplication.applicationContext().getSharedPreferences(sharedPrefName, MODE_PRIVATE)

    fun clearSharedPreferences()= sharedPrefs.edit().clear().apply()


    fun saveState(key: String, value: String) {
        val editor = sharedPrefs.edit()
        editor.putString(key, value)
        editor.apply()
    }

    fun getState(key: String): String? {
        return sharedPrefs.getString(key, "")
    }

    fun saveStateBoolean(key:String,value:Boolean){
        val editor = sharedPrefs.edit()
        editor.putBoolean(key, value)
        editor.apply()
    }

    fun getStateBoolean(key: String): Boolean {
        return sharedPrefs.getBoolean(key, true)
    }

    /*fun clearState(key: String) {
        val editor = sharedPrefs.edit()
        editor.remove(key)
        editor.apply()
    }*/

    fun savePartner(partner: UserResponseModel) {

        val jsonString = gson.toJson(partner)
        saveState(AppConstants.partner, jsonString)
    }

    fun getPartner(): UserResponseModel? {
        val json = getState(AppConstants.partner) ?: return null
        return gson.fromJson(json, UserResponseModel::class.java)

    }


    fun saveUser(user: UserResponseModel) {
        val storedUser: UserResponseModel? = getUser()
        if (user.authentication == null) {
            user.authentication = storedUser?.authentication
        }

        val jsonString = gson.toJson(user)
        saveState(AppConstants.user, jsonString)
    }

    fun getUser(): UserResponseModel? {
        val json = getState(AppConstants.user) ?: return null
        return gson.fromJson(json, UserResponseModel::class.java)
    }

    /*fun saveMessage(roomId: String, time: Long) {
        var messages = getMessages()
        if (messages == null) {
            messages = mutableMapOf()
        }
        messages[roomId] = time
        val jsonString = gson.toJson(messages)
        saveState("chatMessages", jsonString)
    }

    fun getMessages(): MutableMap<String, Long>? {
        val json = getState("chatMessages")
        if (json == null) {
            return mutableMapOf()
        }
        val mapType = object : TypeToken<MutableMap<String, Long>>() {}.getType()
        return gson.fromJson(json, mapType)
    }

    fun clearMessages() {
        clearState("chatMessages")
    }

    fun saveClearChat(roomId: String, time: Long) {
        var messages = getClearChats()
        if (messages == null) {
            messages = mutableMapOf()
        }
        messages[roomId] = time
        val jsonString = gson.toJson(messages)
        saveState("clearChats", jsonString)
    }*/

    fun getClearChats(): MutableMap<String, Long> {
        val json = getState("clearChats")
        if (json == null) {
            return mutableMapOf()
        }
        val mapType = object : TypeToken<MutableMap<String, Long>>() {}.getType()
        return gson.fromJson(json, mapType) ?: mutableMapOf()
    }


    /*fun clearUser() {
        clearState("user")
    }

    fun clearPartner() {
        clearState("partner")
    }*/

    fun onPartnerFetched(callback: (UserResponseModel) -> Unit) {
        val partner = getPartner()
        if (partner == null) {
            val user = getUser()
            val getProfileRequest: MutableMap<String, Any?> = mutableMapOf(
                "_id" to user?.userDetails?.matchUserId
            )

            var disposable =
                ApiService.instance.getProfile(getProfileRequest)
                    .subscribeOn(Schedulers.io())
                    .observeOn(AndroidSchedulers.mainThread())
                    .subscribe(
                        { result -> showPartnerResult(result, callback) },
                        { error -> showPartnerError(error.message) }
                    )
        } else {
            callback(partner)
        }
    }

    private fun showPartnerResult(partnerResponse: UserResponseModel, callback: (UserResponseModel) -> Unit) {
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