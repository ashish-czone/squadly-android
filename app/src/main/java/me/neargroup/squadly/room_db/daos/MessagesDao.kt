package me.neargroup.squadly.room_db.daos

import androidx.lifecycle.LiveData
import androidx.room.*
import me.neargroup.squadly.room_db.tables.MessageModel
import io.reactivex.Flowable

@Dao
interface MessagesDao {

    @Insert
    fun insert(vararg messages: MessageModel)

    @Update
    fun update(message: MessageModel)

    @Delete
    fun delete(message: MessageModel)

    @Query("Select * from Messages where match_id = :matchId order by date desc")
    fun getMessagesOfSquad(matchId: String): LiveData<List<MessageModel>>

    @Query("Select * from Messages where match_id= :matchId order by date desc limit 1")
    fun getLastMessageOfSquad(matchId: String): LiveData<MessageModel>


    @Query("Select Count(*) from Messages where messageId= :messageId")
    fun getMessageExistOrNot(messageId: String): Int

    @Query("Select Max(date) from Messages where match_id = :matchId")
    fun getDateTimeOfSquad(matchId: String): Flowable<Long?>

    @Query("Delete from Messages where match_id= :matchId")
    fun deleteCurrentChat(matchId: String)

    @Query("Update messages set date =:dateInMillis where messageId =:msgId")
    fun updateMessage(dateInMillis: Long, msgId: String)

}