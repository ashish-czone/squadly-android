package com.czone.squadly.Models

import java.util.*


class SquadMessage(
    var id: String,
    //Squad's users
    var match_id: String?,
    var match_squad_id: String?,
    var user1: SquadMessageUser?,
    var user2: SquadMessageUser?,
    var create_time: Long? = null,
    //last message sent in this group
    var message: String? = null,
    var sent: Long? = null,
    var sender_name: String? = null

)

