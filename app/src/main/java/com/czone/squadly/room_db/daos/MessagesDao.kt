package com.czone.squadly.room_db.daos

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Update
import com.czone.squadly.room_db.tables.MessageModel

@Dao
interface MessagesDao {

    @Insert
    fun insert(vararg messages:MessageModel)

    @Update
    fun update(message: MessageModel)

    @Delete
    fun delete(message: MessageModel)



}