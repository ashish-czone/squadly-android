package com.czone.squadly.models

import androidx.annotation.Keep
import com.google.firebase.firestore.IgnoreExtraProperties

@Keep
@IgnoreExtraProperties
data class SquadThread(
    var id: String?=null,
    //Squad's users
    var match_id: String?=null,
    var match_squad_id: String?=null,
    var user1: SquadThreadUser?=null,
    var user2: SquadThreadUser?=null,
    var create_time: Long? = null,
    //last message sent in this group
    var message: String? = null,
    var sent: Long? = null,
    var sender_name: String? = null
)

