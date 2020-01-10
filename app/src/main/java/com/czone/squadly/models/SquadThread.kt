package com.czone.squadly.models


class SquadThread(
    var id: String,
    //Squad's users
    var match_id: String?,
    var match_squad_id: String?,
    var user1: SquadThreadUser?,
    var user2: SquadThreadUser?,
    var create_time: Long? = null,
    //last message sent in this group
    var message: String? = null,
    var sent: Long? = null,
    var sender_name: String? = null

)

