package com.czone.squadly.utils

import android.content.SharedPreferences
import org.json.JSONObject
import android.content.Context.MODE_PRIVATE
import android.R.id.edit
import android.content.Context


class AppState{

    lateinit var user:JSONObject;

    lateinit var sharedPrefs:SharedPreferences;

    fun saveState(key:String, value: String){
        val editor = sharedPrefs.edit()
        editor.putString(key, value)
        editor.apply()
    }

    fun getState(key: String): String{
        return sharedPrefs.getString(key, "")
    }

    companion object{

        val instance by lazy {
            //AppState.create()
        }

        fun create(context: Context): AppState{
            val inst = AppState()
            inst.sharedPrefs = context.getSharedPreferences("com.squadly", 0);
            return inst
        }
    }
}