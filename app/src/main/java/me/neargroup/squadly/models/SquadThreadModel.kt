package me.neargroup.squadly.models

import androidx.annotation.Keep
import com.google.firebase.firestore.IgnoreExtraProperties


// just for json object to POJO classes
@Keep
@IgnoreExtraProperties
data class SquadThreadModel(
    var id: String?=null,
    //Squad's users
    var match_id: String?=null,
    var match_squad_id: String?=null,
    var user1: ChatUsersModel?=null,
    var user2: ChatUsersModel?=null,
    var create_time: Long? = null,
    //last message sent in this group
    var message: String? = null,
    var sent: Long? = null,
    var sender_name: String? = null
)

