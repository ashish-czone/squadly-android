package com.czone.squadly.room_db

import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.czone.squadly.MainApplication
import com.czone.squadly.room_db.daos.ChatsDao
import com.czone.squadly.room_db.daos.MessagesDao
import com.czone.squadly.room_db.tables.ChatsModel
import com.czone.squadly.room_db.tables.MessageModel
import com.czone.squadly.utils.AppConstants.DB_VERSION
import com.czone.squadly.utils.AppConstants.SQUADLY_DB_NAME

@Database(entities = [MessageModel::class,ChatsModel::class], version = DB_VERSION, exportSchema = false)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {


    companion object {
        private var appDatabase: AppDatabase? = null

        fun getInstance(): AppDatabase? {
            if (appDatabase == null) {
                appDatabase = Room.databaseBuilder(
                    MainApplication.applicationContext(),
                    AppDatabase::class.java, SQUADLY_DB_NAME
                ).build()
            }
            return appDatabase
        }
    }


    abstract fun getMessagesDao():MessagesDao

    abstract fun getChatsDao(): ChatsDao

}