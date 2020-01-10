package com.czone.squadly.room_db.tables

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.ForeignKey.CASCADE
import androidx.room.PrimaryKey


@Entity(
    tableName = "Messages",
    foreignKeys = [ForeignKey(
        entity = ChatsModel::class,
        parentColumns = arrayOf("chat_id"),
        childColumns = arrayOf("chat_id"),
        onDelete = CASCADE
    )]
)
class MessageModel(

    @PrimaryKey var messageId: String,
    @ColumnInfo(name = "chat_id") var chatId: String,
    var attachmentType: Long?,
    var matchId: String?,
    var sendName: String?,
    var senderId: String?,
    var body: String?,
    var date: Long?,
    var msgStatus: Long?
)