package com.czone.squadly.room_db.daos

import androidx.room.*
import com.czone.squadly.room_db.tables.ChatsModel
import io.reactivex.Flowable


@Dao
interface ChatsDao {


    @Insert
    fun insert(vararg chats: ChatsModel)

    @Update
    fun update(message: ChatsModel)

    @Delete
    fun delete(message: ChatsModel)

    @Query("Select Count(*) from Chats where match_id = :matchId")
    fun getChatCount(matchId: String): Int

    @Query("Select * from Chats")
    fun getChats(): Flowable<List<ChatsModel>>

    @Query("Select * from Chats where match_id= :matchId")
    fun getChat(matchId: String):ChatsModel



}