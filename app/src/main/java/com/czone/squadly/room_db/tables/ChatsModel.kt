package com.czone.squadly.room_db.tables

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.czone.squadly.models.SquadThreadUser

@Entity(tableName = "Chats")
class ChatsModel(
    @PrimaryKey
    @ColumnInfo(name = "chat_id") var chatId: String
    /*var match_id: String?,
    var match_squad_id: String?,
    var user1: SquadThreadUser?,
    var user2: SquadThreadUser?,
    var create_time: Long? = null,
    //last message sent in this group
    var message: String? = null,
    var sent: Long? = null,
    var sender_name: String? = null*/
)