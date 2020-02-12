package me.neargroup.squadly.room_db


import androidx.room.TypeConverter
import me.neargroup.squadly.models.ChatUsersModel
import com.google.gson.Gson

class Converters {

    companion object {

        @TypeConverter
        @JvmStatic
        fun fromStringToSquad(value: String): ChatUsersModel? {
            return Gson().fromJson(value, ChatUsersModel::class.java)
        }

        @TypeConverter
        @JvmStatic
        fun fromSquadToString(squadUser:ChatUsersModel?): String {
            return Gson().toJson(squadUser)
        }
    }
}
