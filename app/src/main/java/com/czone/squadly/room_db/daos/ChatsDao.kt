package com.czone.squadly.room_db.daos

import androidx.lifecycle.LiveData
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

    @Query("Select * from Chats order by sent desc")
    fun getChats(): LiveData<List<ChatsModel>>

    @Query("Select * from Chats where match_id= :matchId")
    fun getChat(matchId: String):Flowable<ChatsModel>

    @Query("Select * from Chats where match_id= :matchId")
    fun getParticularChat(matchId: String):ChatsModel

    @Query("Select Max(sent) from Chats where match_id= :matchId")
    fun getMaxSentTime(matchId:String):Flowable<Long>

}