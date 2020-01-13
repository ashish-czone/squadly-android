package com.czone.squadly.room_db


import androidx.room.TypeConverter
import com.czone.squadly.models.SquadThreadUser
import com.google.gson.Gson

class Converters {

    companion object {

        @TypeConverter
        @JvmStatic
        fun fromStringToSquad(value: String): SquadThreadUser? {
            return Gson().fromJson(value, SquadThreadUser::class.java)
        }

        @TypeConverter
        @JvmStatic
        fun fromSquadToString(squadUser:SquadThreadUser?): String {
            return Gson().toJson(squadUser)
        }
    }
}
