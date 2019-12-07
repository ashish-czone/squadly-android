package com.czone.squadly.utils

import android.content.SharedPreferences
import org.json.JSONObject
import android.content.Context.MODE_PRIVATE
import android.R.id.edit
import android.content.Context
import com.czone.squadly.MainApplication
import com.czone.squadly.Models.User
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken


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

    fun savePartner(partner: User){

        val jsonString = gson.toJson(partner)
        saveState("partner", jsonString)
    }

    fun getPartner():User?{
        val json = getState("partner")
        if(json == null){
            return null
        }
        return gson.fromJson(json, User::class.java)

    }

    fun saveUser(user: User){
        val storedUser: User? = AppState.create().getUser()
        if(user.authentication == null){
            user.authentication = storedUser?.authentication
        }
        if(user.partner == null){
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

    fun saveMessage(roomId:String, time: Long){
        var messages = getMessages()
        if(messages == null){
            messages = mutableMapOf()
        }
        messages[roomId] = time
        val jsonString = gson.toJson(messages)
        saveState("chatMessages", jsonString)
    }

    fun getMessages(): MutableMap<String, Long>?{
        val json = getState("chatMessages")
        if(json == null){
            return mutableMapOf()
        }
        val mapType = object : TypeToken<MutableMap<String, Long>>() {}.getType()
        return gson.fromJson(json, mapType)
    }

    fun clearMessages(){
        clearState("chatMessages")
    }

    fun saveClearChat(roomId:String, time: Long){
        var messages = getClearChats()
        if(messages == null){
            messages = mutableMapOf()
        }
        messages[roomId] = time
        val jsonString = gson.toJson(messages)
        saveState("clearChats", jsonString)
    }

    fun getClearChats(): MutableMap<String, Long>{
        val json = getState("clearChats")
        if(json == null){
            return mutableMapOf()
        }
        val mapType = object : TypeToken<MutableMap<String, Long>>() {}.getType()
        return gson.fromJson(json, mapType) ?: mutableMapOf()
    }


    fun clearUser(){
        clearState("user")
    }

    fun clearPartner(){
        clearState("partner")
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