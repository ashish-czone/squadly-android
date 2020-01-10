package com.czone.squadly.room_db.daos

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Update
import com.czone.squadly.room_db.tables.ChatsModel


@Dao
interface ChatsDao {


    @Insert
    fun insert(vararg chats:ChatsModel)

    @Update
    fun update(message: ChatsModel)

    @Delete
    fun delete(message: ChatsModel)

}