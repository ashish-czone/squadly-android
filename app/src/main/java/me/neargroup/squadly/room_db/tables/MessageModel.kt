package me.neargroup.squadly.room_db.tables

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.ForeignKey.CASCADE
import androidx.room.PrimaryKey


@Entity(
    tableName = "Messages",
    foreignKeys = [ForeignKey(
        entity = ChatsModel::class,
        parentColumns = arrayOf("match_id"),
        childColumns = arrayOf("match_id"),
        onDelete = CASCADE
    )]
)
class MessageModel(
    @PrimaryKey var messageId: String,
    @ColumnInfo(name = "match_id") var matchId: String,
    var attachmentType: Long?,
    var sendName: String?,
    var senderId: String?,
    var body: String?,
    var date: Long?,
    var msgStatus: Boolean?

)