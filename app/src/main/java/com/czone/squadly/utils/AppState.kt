package com.czone.squadly.utils

import android.content.SharedPreferences
import org.json.JSONObject
import android.content.Context.MODE_PRIVATE
import android.R.id.edit
import android.content.Context
import com.czone.squadly.MainApplication
import com.czone.squadly.Models.User
import com.google.gson.Gson


class AppState{



    var gson = Gson()

    lateinit var sharedPrefs:SharedPreferences;


    fun saveState(key:String, value: String){
        val editor = sharedPrefs.edit()
        editor.putString(key, value)
        editor.apply()
    }

    fun getState(key: String): String?{
        return sharedPrefs.getString(key, "")
    }

    fun clearState(key: String){
        val editor = sharedPrefs.edit()
        editor.remove(key)
        editor.apply()
    }

    fun saveUser(user: User){
        if(user.authentication == null){
            val storedUser: User? = AppState.create().getUser()
            user.authentication = storedUser?.authentication
            user.partner = storedUser?.partner
        }
        val jsonString = gson.toJson(user)
        saveState("user", jsonString)
    }

    fun getUser():User?{
        val json = getState("user")
        if(json == null){
            return null
        }
        return gson.fromJson(json, User::class.java)

    }

    fun clearUser(){
        clearState("user")
    }

    companion object{

        val prefs: SharedPreferences by lazy {
            AppState.create().sharedPrefs
        }

        fun create(): AppState{
            val inst = AppState()
            inst.sharedPrefs = MainApplication.applicationContext().getSharedPreferences("com.squadly", 0);
            return inst
        }
    }
}