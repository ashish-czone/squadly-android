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

    @Query("Update chats SET isRead=:isRead Where match_id = :matchId")
    fun updateIsRead(isRead: Boolean, matchId: String)

    @Query("Update chats SET isRead=:isRead, sent= :sent , message= :clearMessage, senderId= :userId Where match_id = :matchId")
    fun updateWhenDeleted(
        isRead: Boolean,
        sent: Long,
        matchId: String,
        clearMessage: String,
        userId: String
    )

    @Query("Update chats SET isRead=:isRead , senderName=:senderName, senderId=:senderId, sent=:sent, message=:body Where match_id=:matchId")
    fun updateChat(
        isRead: Boolean,
        senderName: String,
        senderId: String,
        sent: Long,
        body: String,
        matchId: String
    )

    @Query("Select Count(*) from Chats where match_id = :matchId")
    fun getChatCount(matchId: String): Int

    @Query("Select * from Chats order by sent desc")
    fun getChats(): LiveData<List<ChatsModel>>

    @Query("Select * from Chats where match_id= :matchId")
    fun getChat(matchId: String): Flowable<ChatsModel>


    @Query("Select sent from Chats where match_id= :matchId")
    fun getMaxSentTime(matchId: String): Long

    @Query("Select * from Chats")
    fun getSent(): LiveData<List<ChatsModel>>

    @Query("Delete from Chats where match_id not in (:idList)")
    fun deleteChat(idList: List<String>)

    @Query("Select match_id from Chats")
    fun getAllMatchIds():LiveData<List<String>>

}